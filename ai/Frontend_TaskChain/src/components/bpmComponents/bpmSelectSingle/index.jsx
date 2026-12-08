import { useContext, useEffect, useState } from 'react'
import { request } from 'src/apis'
import { NodeContext } from 'src/utils'
import s from './bpmSelectSingle.module.scss'
import { I18NS } from 'src/utils/i18ns'

const { LazyPlugin, REQUEST_ERROR } = livecloud
/**
 * 下拉框单选组件
 * @param {*} props 
 * @returns 
 */
export function BpmSelectSingle(props) {
  
  const { defaultValue, data, linkId, name, updateSelectedNode } = props

  const { selectedNode } = useContext(NodeContext)

  const [ value, setValue ] = useState(data ?? (defaultValue ?? { id: -1, value: -1, label: I18NS.PLEASE_SELECT_MODEL }))
  
  const [ model, setModel ] = useState(null)
  
  /** 获取列表 */
  const getModel = async () => {
    const res = await request(`/livecloud/operate.pagex?event=taskChain.list&id=${linkId}&node=${selectedNode.data.id}&operate=${name}`)
    if (res === REQUEST_ERROR) return
    setModel(res?.data?.map(t => ({ ...t, value: t.id })))
  }
  
  useEffect(() => {
    getModel()
  }, [])

  return <div className={`b-fx ${s.root}`}>
    {
      model?.length > 0 && <LazyPlugin.Select
        options={model}
        value={value}
        placeholder={I18NS.PLEASE_SELECT}
        className='bpmPopover'
        onChange={(val) => {
          setValue(val)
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
  </div>
}