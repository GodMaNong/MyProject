import { useContext, useEffect, useState } from 'react'
import { NodeContext } from 'src/utils'
import s from './bpmOutputField.module.scss'

const { LazyPlugin } = livecloud
/** 输出字段控件 */
export function BpmOutputField(props) {
  const { data:initData, updateSelectedNode, defaultValue  } = props

  const { selectedNode } = useContext(NodeContext)
  
  const [ data, setData ] = useState(initData)

  return <div className={`b-fx b-fx-col ${s.root}`}>
    {data?.map((item, index) => (
      <div key={index} className={`b-fx ${s.item}`}>
        <div className={s.name}>
          <span className={s.circle} />
          <LazyPlugin.Input
            value={item?.value}
            closeSearch={true}
            onChange={(value) => {
              const newData = data.map((t) => (t.name == item.name ? { ...t, value } : t))
              setData(newData)
              const newOperate = selectedNode.data.operate?.map(item => {
                if (item.name == props.name) {
                  return { ...item, data: newData }
                } else {
                  return item
                }
              })
              const _newData = { ...selectedNode.data, operate: newOperate }
              updateSelectedNode({ ...selectedNode, data: _newData })
            }}
          />
        </div>
        <div className={s.description}> {item?.description}</div>
      </div>
    ))}
  </div>
}