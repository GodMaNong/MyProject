import { useRef, useContext, useState, useCallback } from 'react'
import { addLabelValueToNodes, getUpstreamNodesData, NodeContext } from 'src/utils'
import { ButtonBase, Popover } from '@livebos/ui'
import { MenuNode } from './menu/MenuNode'
import { I18NS } from 'src/utils/i18ns'
import s from './bpmGlobalVariable.module.scss'
import { BpmModel } from 'src/components/bpmModel'

const { isArray, LazyPlugin, icons: { SvgIcon } } = livecloud

/** 全局变量设置组件 */ 
export function BpmGlobalVariable(props) {

  const { data, updateSelectedNode, defaultValue, type } = props

  const { selectedNode, nodes, edges, globalParams } = useContext(NodeContext)

  /** 获取节点变量 */
  const nodeVariables = selectedNode ? getUpstreamNodesData(selectedNode.id, nodes, edges, false, globalParams) : []
  // 左侧下拉组件数据
  const leftComponentsData = addLabelValueToNodes(nodeVariables)
  // 右侧下拉组件数据
  const rightComponentsData = addLabelValueToNodes(nodeVariables, true, 0, 0)

  // 初始格式
  const initialFormat = [ { name: '', value: '' } ]

  const [ renderComponentsData, setRenderComponentsData ] = useState(isArray(data ?? defaultValue) ? ((data ?? defaultValue) ?? initialFormat) : initialFormat)

  const [ choseId, setChoseId ] = useState(null)

  const [ open, setOpen ] = useState(false)

  const [ anchorEls, setAnchorEls ] = useState({ left: null, right: null })
  
  const leftComponentRef = useRef(null)
  const rightComponentRef = useRef(null)

  // 添加变量
  const addVariable = () => {
    setRenderComponentsData([ ...renderComponentsData, { name: '', value: '' } ])
  }

  // 删除弹窗
  const handleDel = (index) => {
    setChoseId(index)
    setOpen(true)
  }
  // 关闭删除弹窗
  const handleCloseDelOperateLine = () => {
    setOpen(false)
    setChoseId(null)
  }
  // 删除变量
  const handleDelete = () => {
    const newValue = renderComponentsData.filter((item, index) => index !== choseId)
    setRenderComponentsData(newValue)
    const newOperate = selectedNode.data.operate?.map(item => {
      if (item.name == props.name) {
        return { ...item, data: newValue }
      } else {
        return item
      }
    })
    const newData = { ...selectedNode.data, operate: newOperate }
    updateSelectedNode({ ...selectedNode, data: newData })
    handleCloseDelOperateLine()
  }

  // 修改左侧组件值
  const handleLeftTypeChange = (value, index) => {
    const newRenderData = renderComponentsData.map((item, i) => {
      if (i === index) {
        return { ...item, name: value }
      } else {
        return item
      }
    })
    setRenderComponentsData(newRenderData)
    const newOperate = selectedNode.data.operate?.map(item => {
      if (item.name == props.name) {
        return { ...item, data: newRenderData }
      } else {
        return item
      }
    })
    const newData = { ...selectedNode.data, operate: newOperate }
    updateSelectedNode({ ...selectedNode, data: newData })
  }

  // 修改右侧组件值
  const handleRightTypeChange = (value, index) => {
    const newRenderData = renderComponentsData.map((item, i) => {
      if (i === index) {
        return { ...item, value: value }
      } else {
        return item
      }
    })
    setRenderComponentsData(newRenderData)
    const newOperate = selectedNode.data.operate?.map(item => {
      if (item.name == props.name) {
        return { ...item, data: newRenderData }
      } else {
        return item
      }
    })
    const newData = { ...selectedNode.data, operate: newOperate }
    updateSelectedNode({ ...selectedNode, data: newData })
  }

  return <div className={`b-fx b-fx-col ${s.root}`}>
    <div className={s.toolBar}>
      <ButtonBase className={`b-fx b-j-c ${s.button}`} onClick={addVariable}>
        <SvgIcon href='#LiveCloud-common-tianjia' fill='#E5EAF3' size='0.875rem' />
        {I18NS.ADD_VARIABLE}
      </ButtonBase>
    </div>
    <div className={s.tableContainer}>
      {
        renderComponentsData?.length > 0 ?
          <>
            {
              renderComponentsData.map((item, index) => {
                const isLeftOpen = Boolean(anchorEls.left) && choseId === index
                const isRightOpen = Boolean(anchorEls.right) && choseId === index

                return (
                  <div key={index} className={`b-fx b-jx ${s.resourceItem}`}>
                    {/* 左侧 */}
                    <div className={s.resourceName}>
                      <div
                        className={`b-fx ${s.componentItemComponent} ${isLeftOpen && s.openPopover}`}
                        ref={leftComponentRef}
                      >
                        <div className={`b-fx ${s.label}`} title={item.name}>
                          <LazyPlugin.Input
                            value={item.name ?? ''}
                            closeSearch={true}
                            className={s.input}
                            placeholder={I18NS.PLEASE_SELECT_OR_INPUT}
                            onChange={(value) => handleLeftTypeChange(value, index)}
                          />
                          {/* <span className={'b-ellipsis'} style={{ opacity: item.name ? 1 : 0.5 }}>{item.name || I18NS.PLEASE_SELECT}</span> */}
                        </div>
                        <div
                          className={s.arrow}
                          onClick={(e) => {
                            e.stopPropagation()
                            setAnchorEls({ left: leftComponentRef.current, right: null })
                            setChoseId(index)
                          }}
                        >
                          <SvgIcon href='#LiveCloud-common-xiangxiajiantou2' fill='#999' size='0.65rem' />
                        </div>
                      </div>
                      <Popover
                        open={isLeftOpen}
                        anchorEl={anchorEls.left}
                        className={s.bpmGlobalVariablePopover}
                        onClose={() => setAnchorEls({ left: null, right: null })}
                        anchorOrigin={{ vertical: 'bottom', horizontal: 'right' }}
                        transformOrigin={{ vertical: 'top', horizontal: 'right' }}
                      >
                        <div style={{ width: anchorEls?.left ? `calc(${anchorEls?.left?.getBoundingClientRect().width}px - var(--spacing) - var(--spacing) - 2px)` : 'auto' }}>
                          {leftComponentsData?.length > 0 ? (
                            leftComponentsData.map((menuItem, idx) => (
                              <MenuNode
                                key={idx}
                                nodeData={menuItem}
                                layer={0}
                                onChange={(val) => {
                                  handleLeftTypeChange(val, index)
                                  setAnchorEls({ left: null, right: null })
                                }}
                              />
                            ))
                          ) : (
                            <livecloud.icons.EmptyIcon className={s.emptyIcon} />
                          )}
                        </div>
                      </Popover>
                    </div>

                    {/* 右侧 */}
                    <div className={s.resourceValue}>
                      <div
                        className={`b-fx ${s.componentItemComponent} ${isRightOpen && s.openPopover}`}
                        ref={rightComponentRef}
                      >
                        <div className={`b-fx ${s.label}`} title={item.value}>
                          <LazyPlugin.Input
                            value={item.value ?? ''}
                            closeSearch={true}
                            className={s.input}
                            placeholder={I18NS.PLEASE_SELECT_OR_INPUT}
                            onChange={(value) => handleRightTypeChange(value, index)}
                          />
                          {/* <span className={'b-ellipsis'} style={{ opacity: item.value ? 1 : 0.5 }}>{item.value || I18NS.PLEASE_SELECT}</span> */}
                        </div>
                        <div
                          className={s.arrow}
                          onClick={(e) => {
                            e.stopPropagation()
                            setAnchorEls({ left: null, right: rightComponentRef.current })
                            setChoseId(index)
                          }}
                        >
                          <SvgIcon href='#LiveCloud-common-xiangxiajiantou2' fill='#999' size='0.65rem' />
                        </div>
                      </div>
                      <Popover
                        open={isRightOpen}
                        anchorEl={anchorEls.right}
                        className={s.bpmGlobalVariablePopover}
                        onClose={() => setAnchorEls({ left: null, right: null })}
                        anchorOrigin={{ vertical: 'bottom', horizontal: 'right' }}
                        transformOrigin={{ vertical: 'top', horizontal: 'right' }}
                      >
                        <div style={{ width: anchorEls?.right ? `calc(${anchorEls?.right?.getBoundingClientRect().width}px - var(--spacing) - var(--spacing) - 2px)` : 'auto' }}>
                          {rightComponentsData?.length > 0 ? (
                            rightComponentsData.map((menuItem, idx) => (
                              <MenuNode
                                key={idx}
                                nodeData={menuItem}
                                layer={0}
                                onChange={(val) => {
                                  handleRightTypeChange(val, index)
                                  setAnchorEls({ left: null, right: null })
                                }}
                              />
                            ))
                          ) : (
                            <livecloud.icons.EmptyIcon className={s.emptyIcon} />
                          )}
                        </div>
                      </Popover>
                    </div>

                    <div className={s.deleteButton} onClick={() => handleDel(index)}>
                      <SvgIcon href='#LiveCloud-common-shanchu' size='0.875rem' fill='red' />
                    </div>
                  </div>
                )
              }
              )}
          </>
          :
          <livecloud.icons.EmptyIcon />
      }
    </div>
    <BpmModel
      open={open}
      handleSubmit={handleDelete}
      handleCancel={handleCloseDelOperateLine}
      msg={I18NS.DELETE_CONFIRM_GENERAL}
    />
  </div>

}