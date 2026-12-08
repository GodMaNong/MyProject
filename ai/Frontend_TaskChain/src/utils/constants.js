/** 组件类型 */
export const COMPONENT_TYPES = {
  /** 文本框 */
  TEXT:             1,
  /** 输入框 */
  INPUT:            2,
  /** 下拉框单选 */
  SELECT_SINGLE:    3,
  /** 下拉框多选 */
  SELECT_MULTI:     4,
  /** 开关 */
  SWITCH:           5,
  /** MD */
  MD:               6,
  /** 节点变量 */
  NODE_VARIABLE:    7,
  /** （单选） 模型渲染，提示词，节点变量 */
  MODEL_RENDER:     8,
  /** 输入变量控件 */
  INPUT_VARIABLE:   11,
  /** 输出字段控件 */
  OUTPUT_FIELD:     12,
  /** 列表 */
  SELECT_LIST:      13,
  /** 全局变量设置 */
  GLOBAL_VARIABLE:  14,
  /** 循环的输入组件 */
  LOOP_INPUT:       15,
  /** 循环体组件 */
  LOOP_BODY:        16,
  /** 问题 */
  QUESTION:         20,
  /** 条件分支 */
  CONDITION_BRANCH: 21,
  /** 意图 */
  INTENT:           22
}

/** ai模型里参数配置的组件类型 */
export const AI_MODEL_PARAM_COMPONENT_TYPES = {
  /** 文本框 */
  TEXT:          1,
  /** 滑块 */
  SLIDER:        2,
  /** 开关 */
  SWITCH:        3,
  /** 选择控件 */
  SELECT_SINGLE: 4
}

/** 意图模型里参数配置的组件类型 */
export const INTENT_MODEL_PARAM_COMPONENT_TYPES = {
  /** 文本框 */
  TEXT: 1,
  /** 案例 */
  CASE: 9
}
/** 条件分支组件 */
export const CONDITION_BRANCH_COMPONENT_TYPES = {
  /** 字段 */
  FIELD:          'field',
  FIELD_TWO:      'field2',
  /** 比较操作符 */
  COMPARE:        'compare',
  /** 判断条件操作符 */
  JUDGE_OPERATOR: 'judge'
}
