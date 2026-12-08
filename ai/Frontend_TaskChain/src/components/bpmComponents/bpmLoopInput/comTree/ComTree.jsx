import { useContext, useState } from 'react'
import { Accordion, AccordionSummary, AccordionDetails, IconButton, Popover, ButtonBase } from '@livebos/ui'
import clsx from 'clsx'
import { useStyle } from './styles'
import { addLabelValueToNodes, getUpstreamNodesData, NodeContext } from 'src/utils'
import { I18NS } from 'src/utils/i18ns'
import { MenuNode } from '../menu/MenuNode'
import s from './comTree.module.scss'

const { LazyPlugin, icons: { SvgIcon } } = livecloud

let CHANGE_VALUE_TYPE = {
  NAME:        'name',
  UTILE_TYPE:  'utileType',
  VALUE:       'value',
  CHILDREN:    'children',
  DESCRIPTION: 'description'
}

export function ComTree(props) {

  const { nodeData, handleDelRow, layer, index, handleChange } = props
  const { children = [], id, name, utileType, disabled, value, description } = nodeData

  const { globalParams, selectedNode, nodes, edges } = useContext(NodeContext)
  
  // 定义类型单位数组
  const utilsArr = layer < 4 ? [
    { label: 'String', value: 'String' },
    { label: 'Integer', value: 'Integer' },
    { label: 'Long', value: 'Long' },
    { label: 'Double', value: 'Double' },
    { label: 'Float', value: 'Float' },
    { label: 'Boolean', value: 'Boolean' },
    { label: 'Map', value: 'Map' },
    { label: 'Array', value: 'Array' }
  ] : [
    { label: 'String', value: 'String' },
    { label: 'Integer', value: 'Integer' },
    { label: 'Long', value: 'Long' },
    { label: 'Double', value: 'Double' },
    { label: 'Float', value: 'Float' },
    { label: 'Boolean', value: 'Boolean' },
    { label: 'Array', value: 'Array' }
  ]

  /** 获取节点变量 */
  const nodeVariables = selectedNode ? getUpstreamNodesData(selectedNode.id, nodes, edges, false, globalParams) : []
  // 右侧下拉组件数据
  const dropdownList = addLabelValueToNodes(nodeVariables, true, 0, 0)

  const s = useStyle()
  // 删除当前行
  const handleDel = (e) => {
    e.stopPropagation()
    handleDelRow({ index })
  }
  // 添加子变量
  const handleAddSubVariable = () => {
    // 限制最多设置五层
    if (layer >= 4) return
    const obj = {
      id:          `${index}.${children?.length}`,
      name:        '',
      utileType:   '',
      value:       '',
      description: '',
      children:    []
    }
    const newChildren = [ ...children, obj ]
    handleChange({ type: CHANGE_VALUE_TYPE.CHILDREN, value: newChildren, index })
  }

  return (
    <div className={s.loopInputAccordionContainer}>
      <Accordion
        key={id}
        TransitionProps={{ unmountOnExit: true }}
        square
        id={id}
        className={`${s.loopInputAccordionRoot} ${utileType?.value === 'Map' ? s.loopInputAccordionRootLine : ''}`}
        expanded={true}
        defaultExpanded={true}
        style={{
          // marginLeft: layer === 0 ? 0 : 5 * layer
          marginLeft: 5
        }}
        onChange={(e, isExpanded) => {
          // ✅ 阻止折叠，如果试图折叠则强制展开
          if (!isExpanded) {
            // 什么也不做，保持展开状态
            return false
          }
        }}
      >
        <AccordionSummary
          id={id}
          className={`${clsx(
            s.loopInputAccordionSummaryRoot
          )}`}
          classes={{ content: s.loopInputMenuContent }}

        >
          <div className={`b-fx ${s.componentArea}`}>
            <LazyPlugin.Input
              placeholder={'参数名'}
              value={name}
              closeSearch={true}
              onChange={(value) => handleChange({ type: CHANGE_VALUE_TYPE.NAME, value, index })}
            />
            <LazyPlugin.Select
              placeholder={I18NS.PLEASE_SELECT}
              options={utilsArr}
              value={utileType}
              className={`${s.bpmPopoverSelected} bpmPopover`}
              closeSearch={true}
              onChange={(value) => handleChange({ type: CHANGE_VALUE_TYPE.UTILE_TYPE, value, index })}
            />
            <RenderMenuTree
              dropdownList={dropdownList}
              disabled={utileType?.value === 'Map'}
              value={value}
              onChange={(value) => handleChange({ type: CHANGE_VALUE_TYPE.VALUE, value, index })}
            />
            <LazyPlugin.Input
              placeholder={'参数描述'}
              value={description}
              closeSearch={true}
              onChange={(value) => handleChange({ type: CHANGE_VALUE_TYPE.DESCRIPTION, value, index })}
            />
            <div className={s.loopInputDeleteButton} onClick={handleDel}>
              <SvgIcon href='#LiveCloud-common-shanchu' size='0.875rem' fill='red' />
            </div>
          </div>
        </AccordionSummary>
        <AccordionDetails className={s.loopInputAccordionDetail}>
          {
            children?.map((node, i) => (
              <ComTree
                key={node.id}
                nodeData={node}
                layer={layer + 1}
                index={`${index}.${i}`}
                handleDelRow={handleDelRow}
                handleChange={handleChange}
              />
            ))
          }
        </AccordionDetails>
      </Accordion >
      {
        utileType?.value === 'Map' && layer < 4 && (
          <div
            className={`b-fx ${s.addSubVariable}`}
            onClick={() => handleAddSubVariable()}
            style={{
              paddingLeft: 8,
              // paddingLeft: layer === 0 ? 8 : 8 * layer + 1,
              // marginLeft:  layer === 0 ? 0 : 5 * layer
              marginLeft:  5
            }}
          >
            <SvgIcon href='#LiveCloud-common-tianjia' fill='#517CF4' size='0.875rem' />
            添加子变量
          </div>
        )
      }
    </div>
  )
}

function RenderMenuTree({ dropdownList, onChange, value, disabled }) {
  const [ val, setVal ] = useState(value)

  const [ anchorEl, setAnchorEl ] = useState(null)

  const handleOpen = (e) => {
    if (disabled) return
    setAnchorEl(e.currentTarget)
  }

  const handleClose = () => {
    if (disabled) return
    setAnchorEl(null)
  }

  return (
    <div className={`b-fx ${s.menuTree}`} style={{ cursor: disabled && 'not-allowed' }}>
      <LazyPlugin.Input
        value={val}
        closeSearch={true}
        disabled={disabled}
        className={disabled ? s.disabledInput : s.input}
        placeholder={I18NS.PLEASE_SELECT_OR_INPUT}
        onChange={(value) => {
          setVal(value)
          onChange(value)
        }}
      />
      <div className={s.arrow} onClick={handleOpen} style={{ cursor: disabled ? 'not-allowed' : 'pointer' }}>
        <SvgIcon href='#LiveCloud-common-xiangxiajiantou2' fill='#999' size='0.65rem' />
      </div>
      <Popover
        open={Boolean(anchorEl)}
        anchorEl={anchorEl}
        className={s.bpmLoopInputPopover}
        onClose={handleClose}
        anchorOrigin={{
          vertical:   'bottom',
          horizontal: 'right'
        }}
        transformOrigin={{
          vertical:   'top',
          horizontal: 'right'
        }}
      >
        <div style={{ minWidth: '11.5rem' }}>
          {
            dropdownList?.length > 0 ?
              dropdownList?.map((item, index) => (
                <MenuNode
                  key={index}
                  nodeData={item}
                  layer={0}
                  onChange={(val) => {
                    setVal(val)
                    onChange(val)
                    setAnchorEl(null)
                  }}
                />
              ))
              :
              <livecloud.icons.EmptyIcon className={s.emptyIcon} />
          }
        </div>
      </Popover>
    </div>
  )
}