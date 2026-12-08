/** 国际化 */
export const I18NS = new Proxy({
  i18ns:                             {},
  /** 助理名称 */
  ASSISTANT_NAME:                    'livecloud.ai.page.assistant.name',
  /** 创建助理 */
  CREATION_ASSISTANT:                'livecloud.ai.page.creation.assistant',
  /** 请输入助理名称 */
  ENTER_ASSISTANT_NAME:              'livecloud.ai.page.enter.assistant.name',
  /** 当前名称 */
  CURRENT_NAME:                      'livecloud.ai.page.current.name',
  /** 新对话 */
  NEW_CONVERSATION:                  'livecloud.ai.page.new.conversation',
  /** 请输入助理名称 */
  THE_ASSISTANT_NAME:                'livecloud.ai.page.enter.the.assistant.name',
  /** 删除 */
  PAGE_DELETE:                       'livecloud.ai.page.delete',
  /** 选择助理 */
  SELECTION_ASSISTANT:               'livecloud.ai.page.selection.assistant',
  /** 助理详情 */
  ASSISTANT_DETAILS:                 'livecloud.ai.page.assistant.details',
  /** 新名称 */
  NEW_NAME:                          'livecloud.ai.page.new.name',
  /** 设定描述 */
  SET_DESCRIPTION:                   'livecloud.ai.page.set.description',
  /** 请输入内容 */
  ENTER_CONTENT:                     'livecloud.ai.page.please.enter.content',
  /** 找不到类型 */
  NOT_FOUND:                         'livecloud.ai.page.type.not.found',
  /** 请输入描述 */
  ENTER_DESCRIPTION:                 'livecloud.ai.page.please.enter.description',
  /** 重命名 */
  PAGE_RENAME:                       'livecloud.ai.page.rename',
  /** 确定要删除{0}吗？ */
  CONFIRM_DELETE:                    'livecloud.ai.page.confirm.delete',
  /** 历史对话 */
  HISTORICAL_DIALOGUE:               'livecloud.ai.page.historical.dialogue',
  /** 确定 */
  PAGE_CONFIRM:                      'livecloud.ai.page.confirm',
  /** 示例：你是一位资深专业会计，凭借深厚财务知识与丰富经验，能精准处理财务数据，依税收政策制税务筹划，敏锐管控财务风险 */
  AN_EXAMPLE:                        'livecloud.ai.page.give.an.example',
  /** 新建对话 */
  NEW_SESSION:                       'livecloud.ai.page.new.session',
  /** 思考中 */
  IN_THINKING:                       'livecloud.ai.page.in.thinking',
  /** 请求失败 */
  REQUEST_FAILED:                    'livecloud.ai.page.request.failed',
  /** 请求出错 */
  REQUEST_ERROR:                     'livecloud.ai.page.request.error',
  /** 取消 */
  PAGE_CANCEL:                       'livecloud.ai.page.cancel',
  /** 请输入名称 */
  ENTER_NAME:                        'livecloud.ai.page.please.enter.name',
  /** 请输入新名称 */
  ENTER_NEW_NAME:                    'livecloud.ai.page.enter.new.name',
  /** 请输入对话名称 */
  SESSION_NAME:                      'livecloud.ai.page.enter.session.name',
  /** 保存 */
  PAGE_SAVE:                         'livecloud.ai.page.save',
  /** 智能助手 */
  INTELLIGENT_ASSISTANT:             'livecloud.ai.page.intelligent.assistant',
  /** 复制成功 */
  SUCCESSFUL_REPLICATION:            'livecloud.ai.page.successful.replication',
  /** 表单生成中.... */
  _FORM_GENERATION:                  'livecloud.ai.page.Form.generation',
  /** AI思考 */
  AI_THINKING:                       'livecloud.ai.page.ai.thinking',
  /** 展开 */
  PAGE_UNFOLD:                       'livecloud.ai.page.unfold',
  /** 收起 */
  PACK_UP:                           'livecloud.ai.page.pack.up',
  /** 图表加载中 */
  ECHARTS_CHART_LOADING_IN_PROGRESS: 'livecloud.ai.page.echarts.chart.loading.in.progress',
  /** 更多 */
  MORE:                              'livecloud.ai.page.more',
  /** 文件类型不支持 */
  FILE_TYPE_NOT_UPLOAD:              'livecloud.ai.page.file.type.not.upload',
  /** 开启新对话 */
  START_NEW_CONVERSATION:            'livecloud.ai.page.start.new.conversation',
  /** 历史会话 */
  HISTORICAL_CONVERSATION:           'livecloud.ai.page.historical.conversation',
  /** 展开侧边栏 */
  EXPAND_THEEBAR:                    'livecloud.ai.page.expand.the.sidebar',
  /** 收起侧边栏 */
  HIDE_THEEBAR:                      'livecloud.ai.page.hide.the.sidebar',
  /** 执行步骤 */
  EXECUTION_STEPS:                   'livecloud.ai.page.execution.steps',
  /** 预览 */
  PREVIEW:                           'livecloud.ai.page.preview'
},
{
  get: (target, key) => target.i18ns[target[key]]
}
)