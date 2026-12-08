import { useCallback, useContext, useEffect, useMemo, useState } from 'react'
import { ButtonBase, Popover } from '@livebos/ui'
import { MenuNode } from './menu/MenuNode'
import { deleteNodeById, getUpstreamNodesData, NodeContext, setValueToNodeById } from 'src/utils'
import { I18NS } from 'src/utils/i18ns'
import { ComTree } from './comTree/ComTree'
import { BpmModel } from 'src/components/bpmModel'
import s from './bpmLoopInput.module.scss'

const { isArray, LazyPlugin, icons: { SvgIcon } } = livecloud
/**
 * 循环输入组件
 * @param {*} props 
 * @returns 
 */
export function BpmLoopInput(props) {

  const { data, updateSelectedNode, defaultValue, type } = props

  const { selectedNode, nodes, edges } = useContext(NodeContext)

  const [ tree, setTree ] = useState(isArray(data ?? defaultValue) ? (data ?? defaultValue) : [])
  
  const [ rowIndex, setRowIndex ] = useState(null)
  
  const [ open, setOpen ] = useState(false)

  /** 添加参数 */
  const handleAdd = () => {
    setTree([ ...tree, {
      id:          tree?.length,
      name:        '',
      utileType:   '',
      value:       '',
      description: '',
      children:    []
    } ])
  }
  /** 打开删除弹窗 */
  const handleDel = (index) => {
    setRowIndex(index)
    setOpen(true)
  }
  // 关闭删除弹窗
  const handleCloseDelOperateLine = () => {
    setOpen(false)
    setRowIndex(null)
  }
  /** 删除当前行  */
  const handleDelRow = () => {
    const newValue = deleteNodeById(tree, rowIndex)
    setTree(newValue)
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

  // 修改值
  const handleChangeValue = ({ type, value, index }) => {
    const newTree = setValueToNodeById(tree, index, value, type)
    setTree(newTree)
    const newOperate = selectedNode.data.operate?.map(item => {
      if (item.name == props.name) {
        return { ...item, data: newTree }
      } else {
        return item
      }
    })
    const newData = { ...selectedNode.data, operate: newOperate }
    updateSelectedNode({ ...selectedNode, data: newData })
  }

  return (
    <div className={`b-fx b-j-c ${s.root}`}>
      <div className={s.toolBar}>
        <ButtonBase className={`b-fx b-j-c ${s.button}`} onClick={handleAdd}>
          <SvgIcon href='#LiveCloud-common-tianjia' fill='#E5EAF3' size='0.875rem' />
          {I18NS.ADD_VARIABLE}
        </ButtonBase>
      </div>
      <div className={s.containerArea}>
        {
          tree?.length > 0 ?
            <>
              {
                tree?.map((node, index) => (
                  <ComTree
                    key={node.id}
                    nodeData={node}
                    layer={0}
                    index={index}
                    handleDelRow={({ index }) => handleDel(index)}
                    handleChange={({ type, value, index }) => handleChangeValue({ type, value, index })}
                  />
                ))
              }
            </>
            :
            <livecloud.icons.EmptyIcon />
        }
      </div>
      <BpmModel
        open={open}
        handleSubmit={handleDelRow}
        handleCancel={handleCloseDelOperateLine}
        msg={I18NS.DELETE_CONFIRM_GENERAL}
      />
    </div>
  )
}
