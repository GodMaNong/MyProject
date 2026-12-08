/** 国际化 */
export const I18NS = new Proxy({
  i18ns:                   {},
  /** 导出模式 */
  EXPORT_MODE:             'livecloud.ai.page.workflow.export.mode',
  /** 范围 */
  EXPORT_SCOPE:            'livecloud.ai.page.workflow.export.scope',
  /** 全部导出 */
  EXPORT_ALL:              'livecloud.ai.page.workflow.export.all',
  /** 可导出字段 */
  EXPORT_FIELDS:           'livecloud.ai.page.workflow.export.fields',
  /** 选中字段 */
  EXPORT_SELECTED:         'livecloud.ai.page.workflow.export.selected',
  /** 导出范围低于最小值 */
  EXPORT_RANGE_BELOW_MIN:  'livecloud.ai.page.workflow.export.range.below.min',
  /** 导出范围高于最大值 */
  EXPORT_RANGE_EXCEED_MAX: 'livecloud.ai.page.workflow.export.range.exceed.max',
  /** 取消 */
  EXPORT_CANCEL:           'livecloud.ai.page.workflow.export.cancel',
  /** 确定 */
  EXPORT_CONFIRM:          'livecloud.ai.page.workflow.export.confirm'
},
{
  get: (target, key) => target.i18ns[target[key]]
}
)