import { useCallback, useContext, useEffect, useMemo, useState } from 'react'
import { DndProvider, useDrag, useDrop } from 'bpm-dnd'
import { ButtonBase, Popover } from '@livebos/ui'
import { getUpstreamNodesData, NodeContext } from 'src/utils'
import { CONDITION_BRANCH_COMPONENT_TYPES } from 'src/utils/constants'
import { MenuNode } from './menu/MenuNode'
import { I18NS } from 'src/utils/i18ns'
import { BpmModel } from 'src/components/bpmModel'
import s from './bpmConditionBranch.module.scss'

const { LazyPlugin, icons: { SvgIcon } } = livecloud
/** 条件分支组件 */
export function BpmConditionBranch(props) {
  const { data, updateSelectedNode, defaultValue, type, placeholder } = props

  const { selectedNode, nodes, edges, globalParams } = useContext(NodeContext)

  const [ list, setList ] = useState(data ?? [])
  const [ open, setOpen ] = useState(false)
  const [ delInfo, setDelInfo ] = useState(null)
  const [ operateType, setOperateType ] = useState(null)

  /** 获取下拉列表 */
  const dropdownList = selectedNode ? getUpstreamNodesData(selectedNode.id, nodes, edges, true, globalParams) : []

  /** 比较操作 */
  const compareOperators = [
    { label: `${I18NS.OPERATOR_EQUAL}(==)`, value: `${I18NS.EQUALS}(==)` },
    { label: `${I18NS.OPERATOR_NOT_EQUAL}(!=)`, value: `${I18NS.OPERATOR_NOT_EQUAL}(!=)` },
    { label: `${I18NS.OPERATOR_GREATER_THAN}(>)`, value: `${I18NS.OPERATOR_GREATER_THAN}(>)` },
    { label: `${I18NS.OPERATOR_LESS_THAN}((<)`, value: `${I18NS.OPERATOR_LESS_THAN}((<)` },
    { label: `${I18NS.OPERATOR_GREATER_EQUAL_EQUAL}(>=)`, value: `${I18NS.OPERATOR_GREATER_EQUAL_EQUAL}(>=)` },
    { label: `${I18NS.OPERATOR_LESS_EQUAL_EQUAL}(<=)`, value: `${I18NS.OPERATOR_LESS_EQUAL_EQUAL}(<=)` },
    { label: `${I18NS.OPERATOR_CONTAINS}`, value: `${I18NS.OPERATOR_CONTAINS}` },
    { label: `${I18NS.OPERATOR_NOT_CONTAINS}`, value: `${I18NS.OPERATOR_NOT_CONTAINS}` },
    { label: `${I18NS.OPERATOR_STARTS_WITH}`, value: `${I18NS.OPERATOR_STARTS_WITH}` },
    { label: `${I18NS.OPERATOR_ENDS_WITH}`, value: `${I18NS.OPERATOR_ENDS_WITH}` }
  ]
  /** 判断条件操作 */
  const judgeOperators = [
    { label: I18NS.LOGIC_AND, value: I18NS.LOGIC_AND },
    { label: I18NS.LOGIC_OR, value: I18NS.LOGIC_OR }
  ]

  /** 添加条件 */
  const handleAdd = () => {
    setList([ ...list, [
      {
        type:    [ CONDITION_BRANCH_COMPONENT_TYPES.FIELD, CONDITION_BRANCH_COMPONENT_TYPES.COMPARE, CONDITION_BRANCH_COMPONENT_TYPES.FIELD_TWO ],
        field:   '',
        compare: '',
        field2:  '',
        judge:   ''
      }
    ] ])
  }

  /** 添加判断条件 */
  const handleAddItem = ({ parentIndex }) => {
    const obj = {
      type:    [ CONDITION_BRANCH_COMPONENT_TYPES.JUDGE_OPERATOR, CONDITION_BRANCH_COMPONENT_TYPES.FIELD, CONDITION_BRANCH_COMPONENT_TYPES.COMPARE, CONDITION_BRANCH_COMPONENT_TYPES.FIELD_TWO ],
      field:   '',
      compare: '',
      field2:  '',
      judge:   { label: 'AND', value: 'AND' }
    }
    const newList = [ ...list ]
    newList[parentIndex] = [ ...newList[parentIndex], obj ]
    setList(newList)
  }

  /** 修改组件值 */
  const handleChange = ({ grandParentIndex, parentIndex, index, type, value }) => {
    const newList = list?.map((t, i) => {
      if (i === grandParentIndex) {
        const item = t?.map((j, k) => {
          if (k === parentIndex) {
            return { ...j, [type]: value }
          } else {
            return j
          }
        })
        return item
      } else {
        return t
      }
    })
    setList(newList)
  }

  /** 打开删除弹窗 */
  const handleOpenDelOperateLine = ({ parentIndex, index, type }) => {
    setOpen(true)
    setOperateType(type)
    setDelInfo(type === 'branch' ? { index } : { parentIndex, index })
  }
  /** 关闭删除弹窗 */
  const handleCloseDelOperateLine = () => {
    setOpen(false)
  }
  /** 删除当前操作行 */
  const handleDelOperateLine = () => {
    const { parentIndex, index } = delInfo
    const newList = [ ...list ]
    newList[parentIndex].splice(index, 1)
    setList(newList)
    handleCloseDelOperateLine()
  }

  /** 删除当前分支 */
  const handleDelBranch = ({ index }) => {
    const newList = [ ...list ]
    newList.splice(index, 1)
    setList(newList)
    handleCloseDelOperateLine()
  }

  useEffect(() => {
    const newOperate = selectedNode.data.operate?.map(item => {
      if (item.name == props.name) {
        return { ...item, data: list }
      } else {
        return item
      }
    })
    const newData = { ...selectedNode.data, operate: newOperate }
    updateSelectedNode({ ...selectedNode, data: newData })
  }, [ list ])

  return <div className={s.root}>
    <div className={s.toolBar}>
      <div className={s.placeholder}>{placeholder}</div>
      <ButtonBase className={`b-fx b-j-c ${s.button}`} onClick={() => handleAdd()}>
        <SvgIcon href='#LiveCloud-common-tianjia' fill='#E5EAF3' size='0.875rem' />
        {I18NS.ADD_BRANCH}
      </ButtonBase>
    </div>
    <div className={s.content}>
      <DndProvider>
        <List
          list={list}
          setList={setList}
          dropdownList={dropdownList}
          compareOperators={compareOperators}
          judgeOperators={judgeOperators}
          handleChange={handleChange}
          handleDelOperateLine={handleDelOperateLine}
          handleOpenDelOperateLine={handleOpenDelOperateLine}
          handleCloseDelOperateLine={handleCloseDelOperateLine}
          open={open}
          operateType={operateType}
          handleAddItem={handleAddItem}
          handleDelBranch={handleDelBranch}
        />
      </DndProvider>
    </div>
  </div>
}

function List({ operateType, handleOpenDelOperateLine, handleCloseDelOperateLine, open, handleDelBranch, handleDelOperateLine, handleAddItem, list, setList, dropdownList, compareOperators, judgeOperators, handleChange }) {

  const onDragEnd = useCallback((fromIndex, toIndex, isTop) => {
    const newList = [ ...list ]
    const removeItem = newList.splice(fromIndex, 1)
    newList.splice(toIndex, 0, removeItem[0])
    setList(newList)

  }, [ list ])

  return (
    <div className={`b-fx b-col ${s.listBox} listBox`}>
      {
        list.map((item, index) => (
          <Item
            key={index}
            index={index}
            name={`${I18NS.CONDITION}${index + 1}`}
            item={item}
            dropdownList={dropdownList}
            compareOperators={compareOperators}
            judgeOperators={judgeOperators}
            handleAddItem={handleAddItem}
            handleOpenDelOperateLine={handleOpenDelOperateLine}
            handleCloseDelOperateLine={handleCloseDelOperateLine}
            open={open}
            operateType={operateType}
            onDragEnd={onDragEnd}
            handleDelOperateLine={handleDelOperateLine}
            handleDelBranch={handleDelBranch}
            handleChange={handleChange}
          />
        ))
      }
    </div>
  )

}

function Item({ operateType, handleOpenDelOperateLine, handleCloseDelOperateLine, open, handleDelBranch, handleDelOperateLine, handleAddItem, item, name, index, onDragEnd, dropdownList, compareOperators, judgeOperators, handleChange }) {

  const [ anchorEls, setAnchorEls ] = useState({ FIELD: null, FIELD_TWO: null })

  const dragInstance = useDrag(() => ({
    config: {
      type: 'list',
      // 把索引作为存放数据
      data: () => index
    },
    dragStart() {
      dragInstance.dragDom.style.opacity = '.2'
    },
    dragEnd() {
      dragInstance.dragDom.style.opacity = '1'
    }
  }), [ index ])

  const dropInstance = useDrop(() => ({
    config: {
      acceptType: new Set([ 'list' ])
    },
    // 进入时触发的函数
    dragOver(monitor) {
      // 拖动到前50%
      // if (monitor.isOverTop()) {
      //   dropInstance.dropDom.className = 'listBox-enter-top'
      // }
      // // 拖动到后50%
      // else {
      //   dropInstance.dropDom.className = 'listBox-enter-bottom'
      // }
    },
    // 离开
    dragLeave() {
      // 拖动的控件离开此控件，还原样式
      // dropInstance.dropDom.className = ''
    },
    // 松开
    drop(monitor) {
      const isTop = monitor.isOverTop()
      // 修改数据
      onDragEnd(monitor.getDragData(), index, isTop)
      // 去除样式
      // dropInstance.dragLeave && dropInstance.dragLeave(monitor)
    }
  }), [ index, onDragEnd ])

  // 当前控件既可以拖拽，也可以放置
  const dropDragRef = useMemo(() => dropInstance.dropRef(dragInstance.dragRef), [])

  const renderComponent = ({ t, type, parentIndex, index, grandParentIndex }) => {
    switch (type) {
      case CONDITION_BRANCH_COMPONENT_TYPES.JUDGE_OPERATOR:
      case CONDITION_BRANCH_COMPONENT_TYPES.COMPARE:
        return <LazyPlugin.Select
          className='bpmPopover'
          value={t[type]}
          placeholder={I18NS.PLEASE_SELECT}
          options={type === CONDITION_BRANCH_COMPONENT_TYPES.COMPARE ? compareOperators : judgeOperators}
          onChange={(value) => handleChange({ parentIndex, grandParentIndex, index, type, value })}
        />
      case CONDITION_BRANCH_COMPONENT_TYPES.FIELD:
      case CONDITION_BRANCH_COMPONENT_TYPES.FIELD_TWO:
        const anchorEl = anchorEls[type]
        const handleOpen = (e) => {
          setAnchorEls(prev => ({ ...prev, [type]: e.currentTarget }))
        }
        const handleClose = () => {
          setAnchorEls(prev => ({ ...prev, [type]: null }))
        }
        return <div className={`b-fx ${s.componentItemComponent} ${Boolean(anchorEl) && s.openPopover}`}  >
          <LazyPlugin.Input
            value={livecloud?.isString(t[type]) ? t[type] : (t[type]?.value ?? '')}
            closeSearch={true}
            className={s.input}
            placeholder={I18NS.PLEASE_SELECT_OR_INPUT}
            onChange={(value) => handleChange({ parentIndex, grandParentIndex, index, type, value })}
          />
          <div className={s.arrow} onClick={handleOpen}>
            <SvgIcon href='#LiveCloud-common-xiangxiajiantou2' fill='#999' size='0.65rem' />
          </div>
          <Popover
            open={Boolean(anchorEl)}
            anchorEl={anchorEl}
            className={s.bpmPopover}
            onClose={handleClose}
            anchorOrigin={{
              vertical:   'bottom',
              horizontal: 'right'
            }}
            transformOrigin={{
              vertical:   'top',
              horizontal: 'right'
            }}
            style={{ marginLeft: '0.3rem' }}
          >
            <div style={{ width: '11.3rem'  }}>
              {
                dropdownList?.length > 0 ?
                  dropdownList?.map((item, index) => (
                    <MenuNode
                      key={index}
                      nodeData={item}
                      layer={0}
                      onChange={(val) => { handleChange({ parentIndex, grandParentIndex, index, type, value: val }) }}
                      close={handleClose}
                    />
                  ))
                  :
                  <livecloud.icons.EmptyIcon className={s.emptyIcon} />
              }
            </div>
          </Popover>
        </div>
      default:
        return console.error(`未适配组件${type}`)
    }
  }

  return (
    <div className={`b-fx ${s.item}`} ref={dropDragRef}>
      <div className={`b-fx ${s.header}`}>
        <div className={`b-fx ${s.dragSvg}`}>
          <SvgIcon href='#LiveCloud-common-duofujian-yidong' fill='#E5EAF3' size='0.875rem' />
          <span>{name}</span>
        </div>
        <div className={`b-fx ${s.delOperate}`} onClick={() => handleOpenDelOperateLine({ index, type: 'branch' })}>
          <SvgIcon href='#LiveCloud-common-shanchu' fill='red' size='0.875rem' />
          {I18NS.DELETE_BRANCH}
        </div>
      </div>
      <div className={`b-fx ${s.component}`}>
        {
          item?.map((t, i) => {
            return (
              <div key={`${index} - ${i}`} className={`b-fx ${s.componentItemBox}`}>
                {
                  t.type?.map((j, k) => (
                    <div className={s.componentItem} key={`${index} - ${i} -${k}`}>
                      {renderComponent({ type: j, parentIndex: i, index: k, grandParentIndex: index, t })}
                    </div>
                  ))
                }
                {
                  t.type?.some(l => l === CONDITION_BRANCH_COMPONENT_TYPES.JUDGE_OPERATOR) && (
                    <div className={s.delItem} onClick={() => handleOpenDelOperateLine({ parentIndex: index, index: i, type: 'component' })}>
                      <SvgIcon href='#LiveCloud-common-shanchu' fill='red' size='0.875rem' />
                    </div>
                  )
                }
              </div>
            )
          })
        }
      </div>
      <div className={s.footer}>
        <ButtonBase className={`b-fx b-j-c ${s.button}`} onClick={() => handleAddItem({ parentIndex: index })}>
          <SvgIcon href='#LiveCloud-common-tianjia' fill='#E5EAF3' size='0.875rem' />
          {I18NS.ADD_NEW}
        </ButtonBase>
      </div>
      <BpmModel
        open={open}
        handleSubmit={operateType === 'branch' ? handleDelBranch : handleDelOperateLine}
        handleCancel={handleCloseDelOperateLine}
        msg={I18NS.DELETE_CONFIRM_GENERAL}
      />
    </div>
  )
}