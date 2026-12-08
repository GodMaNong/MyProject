/** 国际化 */
const v1 = 'livecloud.', v2 = `${v1}markdown.`, v3 = `${v2}control.`, v4 = `${v3}page.`, v5 = `${v4}close.`, v6 = `${v4}table.`, v7 = `${v4}insert.`
export const I18NS = new Proxy({
  i18ns:                          {},
  /** 已上架 */
  LISTED:                         'livecloud.product.ai.status.listed',
  /** 上架 */
  LISTING:                        'livecloud.product.ai.status.listing',
  /** 已发布 */
  PUBLISHED:                      'livecloud.product.ai.status.published',
  /** 待发布 */
  UNPUBLISHED:                    'livecloud.product.ai.status.unpublished',
  /** 当前已被节点使用是否确认删除？ */
  DELETE_CONFIRM:                 'livecloud.product.ai.control.delete.confirm',
  /** 导出 */
  EXPORT:                         'livecloud.product.ai.control.export',
  /** 导入 */
  IMPORT:                         'livecloud.product.ai.control.import',
  /** 提示 */
  TIP:                            'livecloud.product.ai.control.tip',
  /** 是否确认删除？ */
  DELETE_CONFIRM_GENERAL:         'livecloud.product.ai.control.delete.confirm.general',
  /** 数据库已禁用,无法操作 */
  DB_HAS_DISABLED:                'livecloud.product.ai.control.db.has.disabled',
  /** 数据错误 */
  ERROR_DATA:                     'livecloud.product.ai.control.error.data',
  /** 删除知识库数据失败 */
  DELETE_ERROR:                   'livecloud.product.ai.control.delete.error',
  /** 知识库已启用 */
  KNOWLEDGE_BASE_HAS_ENABLED:     'livecloud.product.ai.control.knowledge.base.has.enabled',
  /** 知识库已禁用 */
  KNOWLEDGE_BASE_HAS_DISABLED:    'livecloud.product.ai.control.knowledge.base.has.disabled',
  /** 暂未选择模型 */
  MODEL_NOT_SELECTED:             'livecloud.product.ai.control.model.not.selected',
  /** 模型不存在 */
  MODEL_NOT_FOUND:                'livecloud.product.ai.control.model.not.found',
  /** 更新知识库状态失败 */
  UPDATE_ERROR:                   'livecloud.product.ai.control.update.error',
  /** 数据库存在数据，无法直接删除 */
  DB_HAS_DATA:                    'livecloud.product.ai.control.db.has.data',
  /** 无效的令牌 */
  INVALID_TOKEN:                  'livecloud.product.ai.control.invalid.token',
  /** 数据库不存在 */
  DB_NOT_FOUND:                   'livecloud.product.ai.control.db.not.found',
  /** 应用ID错误 */
  APPID_ERROR:                    'livecloud.product.ai.control.appid.error',
  /** 关闭预览 */
  CLOSE_PREVIEW:                  `${v5}preview`,
  /** 加粗 */
  PAGE_BOLD:                      `${v4}bold`,
  /** 斜体 */
  PAGE_ITALIC:                    `${v4}italic`,
  /** 一级标题 */
  LEVEL_TITLE:                    `${v4}first.level.title`,
  /** 表格 */
  PAGE_TABLE:                     `${v4}table`,
  /** 链接文本 */
  LINK_TEXT:                      `${v4}link.text`,
  /** 退出全屏 */
  EXIT_FULLSCREEN:                `${v4}exit.fullscreen`,
  /** 六级标题 */
  SIXTH_LEVEL_TITLE:              `${v4}sixth.level.title`,
  /** 三级标题 */
  THIRD_LEVEL_TITLE:              `${v4}third.level.title`,
  /** 预览 */
  PAGE_PREVIEW:                   `${v4}preview`,
  /** 表头 3 */
  TABLE_HEADER3:                  `${v6}header3`,
  /** 撤销 */
  PAGE_UNDO:                      `${v4}undo`,
  /** 表头 2 */
  TABLE_HEADER2:                  `${v6}header2`,
  /** 无序列表 */
  UNORDERED_LIST:                 `${v4}unordered.list`,
  /** 表头 1 */
  TABLE_HEADER1:                  `${v6}header1`,
  /** 插入图片链接 */
  IMAGE_LINK:                     `${v7}image.link`,
  /** 引用 */
  PAGE_QUOTE:                     `${v4}quote`,
  /** 代码内容 */
  CODE_CONTENT:                   `${v4}code.content`,
  /** 有序列表 */
  ORDERED_LIST:                   `${v4}ordered.list`,
  /** 五级标题 */
  FIFTH_LEVEL_TITLE:              `${v4}fifth.level.title`,
  /** 标题 */
  PAGE_TITLE:                     `${v4}title`,
  /** 四级标题 */
  FOURTH_LEVEL_TITLE:             `${v4}fourth.level.title`,
  /** 目录导航 */
  DIRECTORY_NAVIGATION:           `${v4}directory.navigation`,
  /** 重做 */
  PAGE_REDO:                      `${v4}redo`,
  /** 插入链接 */
  INSERT_LINK:                    `${v7}link`,
  /** 分割线 */
  HORIZONTAL_RULE:                `${v4}horizontal.rule`,
  /** 关闭目录导航 */
  CLOSE_DIRECTORY_NAVIGATION:     `${v5}directory.navigation`,
  /** 图片描述 */
  IMAGE_DESCRIPTION:              `${v4}image.description`,
  /** 清空 */
  PAGE_CLEAR:                     `${v4}clear`,
  /** 内容 3 */
  PAGE_CONTENT3:                  `${v4}content3`,
  /** 插入代码块 */
  CODE_BLOCK:                     `${v7}code.block`,
  /** 内容 2 */
  PAGE_CONTENT2:                  `${v4}content2`,
  /** 列表项 */
  LIST_ITEM:                      `${v4}list.item`,
  /** 内容 1 */
  PAGE_CONTENT1:                  `${v4}content1`,
  /** 删除线 */
  PAGE_STRIKETHROUGH:             `${v4}strikethrough`,
  /** 二级标题 */
  SECOND_LEVEL_TITLE:             `${v4}second.level.title`,
  /** 放大 */
  PAGE_ZOOM_IN:                   'livecloud.product.ai.control.zoom.in',
  /** 缩小 */
  PAGE_ZOOM_OUT:                  'livecloud.product.ai.control.zoom.out',
  /** 适屏 */
  PAGE_FIT_SCREEN:                'livecloud.product.ai.control.fit.screen',
  /** 全屏 */
  PAGE_FULLSCREEN:                'livecloud.product.ai.control.fullscreen',
  /** 已锁定 */
  LOCKED:                         'livecloud.product.ai.control.locked',
  /** 锁定 */
  LOCK:                           'livecloud.product.ai.control.lock',
  /** 添加节点 */
  ADD_NODE:                       'livecloud.product.ai.control.add.node',
  /** 节点变量 */
  NODE_VARIABLE:                  'livecloud.product.ai.control.node.variable',
  /** 试运行 */
  TRIAL_RUN:                      'livecloud.product.ai.control.trial.run',
  /** 保存 */
  SAVE:                           'livecloud.product.ai.control.save',
  /** 历史版本 */
  HISTORY_VERSION:                'livecloud.product.ai.control.history.version',
  /** 取消 */
  CANCEL:                         'livecloud.product.ai.control.cancel',
  /** 确定 */
  CONFIRM:                        'livecloud.product.ai.control.confirm',
  /** 等于 */
  OPERATOR_EQUAL:                 'livecloud.product.ai.control.operator.equal',
  /** 不等于 */
  OPERATOR_NOT_EQUAL:             'livecloud.product.ai.control.operator.not.equal',
  /** 大于 */
  OPERATOR_GREATER_THAN:          'livecloud.product.ai.control.operator.greater.than',
  /** 小于 */
  OPERATOR_LESS_THAN:             'livecloud.product.ai.control.operator.less.than',
  /** 大于等于 */
  OPERATOR_GREATER_EQUAL_EQUAL:   'livecloud.product.ai.control.operator.greater.equal',
  /** 小于等于 */
  OPERATOR_LESS_EQUAL_EQUAL:      'livecloud.product.ai.control.operator.less.equal',
  /** 包含 */
  OPERATOR_CONTAINS:              'livecloud.product.ai.control.operator.contains',
  /** 不包含 */
  OPERATOR_NOT_CONTAINS:          'livecloud.product.ai.control.operator.not.contains',
  /** 开始于 */
  OPERATOR_STARTS_WITH:           'livecloud.product.ai.control.operator.starts.with',
  /** 结束于 */
  OPERATOR_ENDS_WITH:             'livecloud.product.ai.control.operator.ends.with',
  /** 逻辑与 */
  LOGIC_AND:                      'livecloud.product.ai.control.logic.and',
  /** 逻辑或 */
  LOGIC_OR:                       'livecloud.product.ai.control.logic.or',
  /** 添加分支 */
  ADD_BRANCH:                     'livecloud.product.ai.control.add.branch',
  /** 条件 */
  CONDITION:                      'livecloud.product.ai.control.condition',
  /** 删除分支 */
  DELETE_BRANCH:                  'livecloud.product.ai.control.delete.branch',
  /** 请选择 */
  PLEASE_SELECT:                  'livecloud.product.ai.control.please.select',
  /** 请选择或输入 */
  PLEASE_SELECT_OR_INPUT:         'livecloud.product.ai.control.please.select.or.input',
  /** 新增 */
  ADD_NEW:                        'livecloud.product.ai.control.add.new',
  /** 不能为空 */
  NOT_EMPTY:                      'livecloud.product.ai.control.not.empty',
  /** 添加意图 */
  ADD_INTENT:                     'livecloud.product.ai.control.add.intent',
  /** 编辑意图 */
  EDIT_INTENT:                    'livecloud.product.ai.control.edit.intent',
  /** 请选择模型 */
  PLEASE_SELECT_MODEL:            'livecloud.product.ai.control.please.select.model',
  /** 配置 */
  CONFIG:                         'livecloud.product.ai.control.config',
  /** 高级配置 */
  ADVANCED_CONFIG:                'livecloud.product.ai.control.advanced.config',
  /** 模型选择 */
  MODEL_SELECT:                   'livecloud.product.ai.control.model.select',
  /** 参数配置 */
  PARAM_CONFIG:                   'livecloud.product.ai.control.param.config',
  /** 请输入有效的数字 */
  PLEASE_INPUT_VALID_NUMBER:      'livecloud.product.ai.control.please.input.valid.number',
  /** 序号 */
  SERIAL_NUMBER:                  'livecloud.product.ai.control.serial.number',
  /** 工具 */
  TOOL:                           'livecloud.product.ai.control.tool',
  /** 中文名称 */
  CHINESE_NAME:                   'livecloud.product.ai.control.chinese.name',
  /** 操作 */
  OPERATION:                      'livecloud.product.ai.control.operation',
  /** 多行文本 */
  MULTILINE_TEXT:                 'livecloud.product.ai.control.multiline.text',
  /** 成功 */
  SUCCESS:                        'livecloud.product.ai.control.success',
  /** 失败 */
  FAILURE:                        'livecloud.product.ai.control.failure',
  /** 添加变量 */
  ADD_VARIABLE:                   'livecloud.product.ai.control.task.chain.add.variables',
  /** 新增智能体 */
  ADD_AGENT:                      'livecloud.product.ai.control.add.agent',
  /** 智能体编号 */
  AGENT_ID:                       'livecloud.product.ai.control.agent.id',
  /** 智能体名称 */
  AGENT_NAME:                     'livecloud.product.ai.control.agent.name',
  /** 请输入智能体编号 */
  PLEASE_INPUT_AGENT_ID:          'livecloud.product.ai.control.please.input.agent.id',
  /** 智能体简介 */
  AGENT_DESCRIPTION:              'livecloud.product.ai.control.agent.description',
  /** 请输入智能体简介 */
  PLEASE_INPUT_AGENT_DESCRIPTION: 'livecloud.product.ai.control.please.input.agent.description',
  /** 正在编辑 */
  EDITING_AGENT:                  'livecloud.product.ai.control.editing.agent',
  /** 请输入智能体名称 */
  PLEASE_INPUT_AGENT_NAME:        'livecloud.product.ai.control.please.input.agent.name',
  /** 查看 */
  CONTROL_VIEW_AGENT:             'livecloud.product.ai.control.view',
  /** 添加 */
  CONTROL_ADD_AGENT:              'livecloud.product.ai.control.add'
},
{
  get: (target, key) => target.i18ns[target[key]]
}
)
