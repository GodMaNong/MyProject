package com.apexinfo.livecloud.server.plugins.product.ai.parse.service;

import com.apex.form.User;
import com.apexinfo.livecloud.common.util.Util;
import com.apexinfo.livecloud.server.plugins.product.ai.AIConstant;
import com.apexinfo.livecloud.server.plugins.product.ai.model.EventModel;
import com.apexinfo.livecloud.server.plugins.product.ai.parse.AbstractParseContext;
import org.springframework.http.codec.ServerSentEvent;
import reactor.core.publisher.Flux;

import java.util.List;
import java.util.concurrent.atomic.AtomicReference;

/**
 * @author Youhai Yan
 * @version V1.0
 * @ClassName CommonParseContext
 * @date 2025/3/5 17:38
 * @Description: 通用函数处理回调类
 */
public class CommonParseContext extends AbstractParseContext {
    private String state = "TEXT";

    private final String STATE_TEXT = "TEXT";
    private final String STATE_FUNCTION_START = "FUNCTION_START";
    private final String STATE_FUNCTION_BODY = "FUNCTION_BODY";
    private final String STATE_FUNCTION_END = "FUNCTION_END";

    private final StringBuilder functionBuffer = new StringBuilder();
    private StringBuilder textBuffer = new StringBuilder();

    /**
     * 处理每个 chunk，返回 Flux 支持发送多个事件
     */
    public Flux<ServerSentEvent<EventModel>> processChunk(String service, String messageId, String chunk
            , User user, AtomicReference<StringBuilder> dataAccumulator, EventModel eventModel, List<String> fileList) {

        return Flux.defer(() -> {
            synchronized (this) {  // 添加同步锁确保顺序
                String processedChunk = chunk;
                if (processedChunk.startsWith(AIConstant.PARAM_FLUX_DATA)) {
                    processedChunk = processedChunk.substring(AIConstant.PARAM_FLUX_DATA.length());
                }

                if (Util.isEmpty(service)) {
                    // service为空时，优先使用eventModel返回
                    if (eventModel != null) {
                        return Flux.just(ServerSentEvent.<EventModel>builder()
                                .data(eventModel)
                                .build());
                    }
                    return Flux.just(createTextEvent(messageId, processedChunk));
                }

                if (eventModel != null && eventModel.getType() != 0 && eventModel.getType() != 1) {
                    return Flux.just(ServerSentEvent.<EventModel>builder()
                            .data(eventModel)
                            .build());
                }

                switch (state) {
                    case STATE_TEXT:
                        return handleTextState(service, messageId, processedChunk, user, dataAccumulator, eventModel, fileList);
                    case STATE_FUNCTION_START:
                        return handleFunctionStartState(service, messageId, processedChunk, user, dataAccumulator, eventModel, fileList);
                    case STATE_FUNCTION_BODY:
                        return handleFunctionBodyState(service, messageId, processedChunk, user, dataAccumulator, eventModel, fileList);
                    case STATE_FUNCTION_END:
                        return handleFunctionEndState(service, messageId, processedChunk, user, dataAccumulator, eventModel, fileList);
                    default:
                        return Flux.empty();
                }
            }
        });
    }

    private Flux<ServerSentEvent<EventModel>> handleTextState(String service, String messageId, String chunk
            , User user, AtomicReference<StringBuilder> dataAccumulator, EventModel eventModel, List<String> fileList) {
        if (textBuffer.toString().contains(AIConstant.PARAM_FUNCTION_START)) {
            state = STATE_FUNCTION_START;
            return processChunk(service, messageId, chunk, user, dataAccumulator, eventModel, fileList);
        } else {
            textBuffer.append(chunk);
            if (textBuffer.toString().contains(AIConstant.PARAM_FUNCTION_START)) {
                String text = getStringAfter(textBuffer.toString(), AIConstant.PARAM_FUNCTION_START);
                if (!Util.isEmpty(text)) {
                    chunk = chunk.substring(0, chunk.length() - text.length());
                }
                dataAccumulator.get().append(chunk);

                if (!Util.isEmpty(text)) {
                    state = STATE_FUNCTION_START;
                    return Flux.just(createTextEvent(messageId, chunk + "              \n"))
                            .concatWith(processChunk(service, messageId, text, user, dataAccumulator, eventModel, fileList));
                }
                if (eventModel != null) {
                    return Flux.just(ServerSentEvent.<EventModel>builder().data(eventModel).build());
                }
                return Flux.just(createTextEvent(messageId, chunk));
            } else {
                dataAccumulator.get().append(chunk);
                if (eventModel != null) {
                    return Flux.just(ServerSentEvent.<EventModel>builder().data(eventModel).build());
                }
                return Flux.just(createTextEvent(messageId, chunk));
            }
        }
    }

    private Flux<ServerSentEvent<EventModel>> handleFunctionStartState(String service, String messageId, String chunk
            , User user, AtomicReference<StringBuilder> dataAccumulator, EventModel eventModel, List<String> fileList) {
        if (functionBuffer.toString().contains(AIConstant.PARAM_FUNCTION_END)) {
            state = STATE_FUNCTION_BODY;
            // 进入函数体前清空 textBuffer,避免上一轮 ===FUNCTION_END=== 之后残留的文本污染下一轮判断
            textBuffer.setLength(0);
            return processChunk(service, messageId, chunk, user, dataAccumulator, eventModel, fileList);
        } else {
            functionBuffer.append(chunk);
            if (functionBuffer.toString().contains(AIConstant.PARAM_FUNCTION_END)) {
                return processChunk(service, messageId, chunk, user, dataAccumulator, eventModel, fileList);
            }
            return Flux.empty();
        }
    }

    private Flux<ServerSentEvent<EventModel>> handleFunctionBodyState(String service, String messageId, String chunk
            , User user, AtomicReference<StringBuilder> dataAccumulator, EventModel eventModel, List<String> fileList) {
        if (functionBuffer.toString().contains(AIConstant.PARAM_FUNCTION_END)) {
            String bufferStr = functionBuffer.toString();
            int endIdx = bufferStr.indexOf(AIConstant.PARAM_FUNCTION_END) + AIConstant.PARAM_FUNCTION_END.length();
            // 关键修复:===FUNCTION_END=== 完整出现在 functionBuffer 中,需要从 functionBuffer 末尾取出剩余部分作为 tail。
            // 因为在流式分片时,===FUNCTION_END=== 经常是跨 chunk 累积的(先收到 ===,再收到 FUNCTION_END),
            // 跨边界后的"===FUNCTION_END=== 之后的数据"会留在本帧 chunk 中,所以要把它从 chunk 里取出来。
            String tail;
            if (endIdx < bufferStr.length()) {
                // functionBuffer 中 ===FUNCTION_END=== 之后还有数据(可能是 ===FUNCTION_END=== 之后的文本)。
                // 但因为 ===FUNCTION_END=== 之后的剩余内容其实就是"累积到 functionBuffer 中的所有 chunk"里
                // "===FUNCTION_END=== 结束位置之后"的部分——也就是本次新增 chunk 在 ===FUNCTION_END=== 之后的部分。
                tail = bufferStr.substring(endIdx);
            } else if (chunk != null && chunk.contains(AIConstant.PARAM_FUNCTION_END)) {
                // ===FUNCTION_END=== 完整地在本次 chunk 中(没跨边界),但 chunk 里 ===FUNCTION_END=== 之后还有数据。
                int idx = chunk.indexOf(AIConstant.PARAM_FUNCTION_END);
                String suffix = chunk.substring(idx + AIConstant.PARAM_FUNCTION_END.length());
                if (!Util.isEmpty(suffix)) {
                    tail = suffix;
                } else {
                    tail = null;
                }
            } else {
                tail = null;
            }

            String function = bufferStr.substring(0, endIdx - AIConstant.PARAM_FUNCTION_END.length());
            // 关键修复:提取完 function 后,functionBuffer 立即清空,避免下一轮 ===FUNCTION_START=== 进来时
            // 残留 ===FUNCTION_END=== 字符串导致 contains 判断误命中,造成数据错乱
            functionBuffer.setLength(0);
            textBuffer.setLength(0);
            if (!Util.isEmpty(tail)) {
                textBuffer.append(tail);
            }
            state = STATE_FUNCTION_END;

            // 直接返回 buildFunction 的结果,进度消息和最终结果已正确设置 type。
            // buildFunction 自身会在最后发出 ===FUNCTION_END===,所以本帧 chunk 中的 tail 不会和它混淆。
            Flux<ServerSentEvent<EventModel>> tailFlux = Util.isEmpty(tail)
                    ? Flux.empty()
                    : Flux.defer(() -> processChunk(service, messageId, tail, user, dataAccumulator, eventModel, fileList));
            return buildFunction(service, messageId, function, user, fileList, dataAccumulator)
                    .concatWith(tailFlux)
                    .doFinally(sig -> {
                        // 不管 buildFunction/tailFlux 正常完成还是被取消,
                        // 都确保 functionBuffer 是空的(因为是实例字段,跨多轮调用必须清理)
                        synchronized (this) {
                            functionBuffer.setLength(0);
                        }
                    })
                    .onErrorResume(e -> {
                        state = STATE_TEXT;
                        functionBuffer.setLength(0);
                        dataAccumulator.get().append(chunk);
                        e.printStackTrace();
                        return Flux.just(createTextEvent(messageId, functionBuffer.toString() + chunk));
                    });
        } else {
            functionBuffer.append(chunk);
            return Flux.empty();
        }
    }

    private Flux<ServerSentEvent<EventModel>> handleFunctionEndState(String service, String messageId, String chunk
            , User user, AtomicReference<StringBuilder> dataAccumulator, EventModel eventModel, List<String> fileList) {
        // 走到这一步说明 ===FUNCTION_END=== 已经处理完,所有要发的数据都在 textBuffer / chunk 里。
        state = STATE_TEXT;
        // 兜底清理 functionBuffer(虽然 handleFunctionBodyState 已清,这里再清一次保证进入下一轮时它是空的)
        functionBuffer.setLength(0);

        // 1) textBuffer 里的内容(由 handleFunctionBodyState 填充)直接发出去
        StringBuilder out = new StringBuilder();
        if (textBuffer.length() > 0) {
            out.append(textBuffer);
            textBuffer.setLength(0);
        }

        // 2) 处理 chunk:如果 chunk 中还含 ===FUNCTION_END===(例如这一帧跨了多个 function 调用边界,
        //    或者 chunk 是带"===FUNCTION_END=== + 其它数据 + 下一个 ===FUNCTION_START==="的复合段),
        //    要把第一个 ===FUNCTION_END=== 这个和它之前的数据截掉,只保留 ===FUNCTION_END=== 之后的数据。
        String chunkTail = chunk;
        if (chunkTail != null && chunkTail.contains(AIConstant.PARAM_FUNCTION_END)) {
            int idx = chunkTail.indexOf(AIConstant.PARAM_FUNCTION_END);
            chunkTail = chunkTail.substring(idx + AIConstant.PARAM_FUNCTION_END.length());
        }

        // 3) chunkTail 可能含 ===FUNCTION_START=== 触发下一轮 function 调用,这种走 processChunk 走 handleTextState 处理
        if (chunkTail != null && !chunkTail.isEmpty() && chunkTail.contains(AIConstant.PARAM_FUNCTION_START)) {
            String outStr = out.toString();
            Flux<ServerSentEvent<EventModel>> head = outStr.isEmpty()
                    ? Flux.empty()
                    : Flux.just(createTextEvent(messageId, outStr));
            if (!outStr.isEmpty()) {
                dataAccumulator.get().append(outStr);
            }
            return head.concatWith(processChunk(service, messageId, chunkTail, user, dataAccumulator, eventModel, fileList));
        }

        // 4) chunkTail 是普通文本(没跨新一轮 function),作为 "===FUNCTION_END=== 之后的数据" 追加
        if (chunkTail != null && !chunkTail.isEmpty()) {
            // 去重:避免和 textBuffer(就是 out)内容完全相同时重复发
            if (out.length() == 0 || !chunkTail.contentEquals(out)) {
                out.append(chunkTail);
            }
        }

        if (out.length() > 0) {
            String text = out.toString();
            dataAccumulator.get().append(text);
            return Flux.just(createTextEvent(messageId, text));
        }
        return Flux.empty();
    }

    public static String getStringAfter(String input, String target) {
        int index = input.indexOf(target);
        if (index != -1) {
            int startIndex = index + target.length();
            if (startIndex < input.length()) {
                return input.substring(startIndex);
            }
        }
        return null;
    }
}
