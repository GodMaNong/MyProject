import { useContext, useEffect, useState } from 'react'
import { request } from 'src/apis'
import { addTitleToNodes, findMultipleNodesByIds, NodeContext } from 'src/utils'
import s from './bpmSelectList.module.scss'
import { I18NS } from 'src/utils/i18ns'
import { BpmModel } from 'src/components/bpmModel'

const { LazyPlugin, REQUEST_ERROR, icons: { SvgIcon } } = livecloud
/** 列表组件 */
export function BpmSelectList(props) {
  const { defaultValue, data, linkId, name, updateSelectedNode } = props

  const { selectedNode } = useContext(NodeContext)

  const tempValue = data ?? (defaultValue ?? [])

  const [ value, setValue ] = useState(tempValue ?? [])

  const [ model, setModel ] = useState(null)

  const [ tableData, setTableData ] = useState(tempValue)
  
  const [ open, setOpen ] = useState(false)
  
  const [ choseId, setChoseId ] = useState(null)

  const tableHead = [ I18NS.SERIAL_NUMBER, I18NS.TOOL, I18NS.CHINESE_NAME, I18NS.OPERATION ]

  /** 获取列表 */
  const getModel = async () => {
    const res = await request(`/livecloud/operate.pagex?event=taskChain.list&id=${linkId}&node=${selectedNode.data.id}&operate=${name}`)
    if (res === REQUEST_ERROR) return
    // 递归添加title字段
    const newData = addTitleToNodes(res?.data)
    setModel(newData)
    const tempData = livecloud.isArray(tempValue) ? tempValue : findMultipleNodesByIds(newData, tempValue.split(';'))
    setValue(tempData ?? [])
  }

  /** 删除 */
  const handleDel = (id) => {
    setOpen(true)
    setChoseId(id)
  }

  // 关闭删除弹窗
  const handleCloseDelOperateLine = () => {
    setOpen(false)
    setChoseId(null)
  }
  // 确认删除
  const handleSubmit = () => {
    const newValue = value.filter(item => item.id !== choseId)
    setValue(newValue)
    setTableData(newValue)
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

  useEffect(() => {
    getModel()
  }, [])

  return <div className={`b-fx b-fx-col ${s.root}`}>
    {
      model?.length > 0 && <LazyPlugin.MultipleSelect
        options={model}
        value={value}
        showRootSelectAll={true}
        enableTree={true}
        className='bpmPopover'
        placeholder={I18NS.PLEASE_SELECT}
        onChange={(val) => {
          setValue(val)
          setTableData(val)
          const newOperate = selectedNode.data.operate?.map(item => {
            if (item.name == props.name) {
              return { ...item, data: val }
            } else {
              return item
            }
          })
          const newData = { ...selectedNode.data, operate: newOperate }
          updateSelectedNode({ ...selectedNode, data: newData })
        }}
      />
    }
    <div className={tableData?.length > 0 ? s.tableArea : s.emptyAreaTable} >
      {
        tableData?.length > 0 ?
          <table className={s.table}>
            <thead>
              {
                tableHead.map((item, index) => <th key={index}>{item}</th>)
              }
            </thead>
            <tbody>
              {
                tableData.map((item, index) =>
                  <tr key={index}>
                    <td>{index + 1}</td>
                    <td>{item.code}</td>
                    <td>{item.label}</td>
                    <td>
                      <div className={s.delBtn} onClick={() => handleDel(item.id)}>
                        <SvgIcon href='#LiveCloud-common-shanchu' size='0.875rem' fill='red' />
                      </div>
                    </td>
                  </tr>)
              }
            </tbody>
          </table>
          :
          <livecloud.icons.EmptyIcon />
      }
    </div>
    <BpmModel
      open={open}
      handleSubmit={handleSubmit}
      handleCancel={handleCloseDelOperateLine}
      msg={I18NS.DELETE_CONFIRM_GENERAL}
    />
  </div>
}