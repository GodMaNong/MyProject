import { useState, useRef } from 'react'
import { useAddNodeControls } from './addNodeControls.utils'
import s from './addNodeControls.module.scss'

const { LazyPlugin, icons: { SvgIcon } } = livecloud
export function AddNodeControls(props) {
  const { state, actions } = useAddNodeControls({ ...props })
  const { searchKey, nodeList, draggingItem } = state
  const { searchNodes, handleDragStart, handleDragEnd } = actions

  return (
    <div className={`b-fx b-fx-col ${s.addNodeControls}`}>
      <div className={`b-fx ${s.header}`}>
        <SvgIcon href='#LiveCloud-common-sousuo' size='0.875rem' fill='#fff' />
        <LazyPlugin.Input
          placeholder='搜索节点'
          value={searchKey}
          onChange={searchNodes}
          closeSearch={true}
        />
      </div>
      <div className={s.nodeList}>
        {nodeList.map((nodeType) => (
          <div
            key={nodeType.id}
            className={`b-ellipsis b-fx ${s.nodeItem} ${nodeType?.operate?.length > 0 ? '' : s.disabled} ${draggingItem?.id === nodeType.id ? s.dragging : ''}`}
            draggable={nodeType?.operate ? true : false}
            onDragStart={(e) => handleDragStart(e, nodeType)}
            onDragEnd={handleDragEnd}
            style={{ display: nodeType?.display || 'flex' }}
          >
            <div className={`b-fx ${s.nodeInfo}`}>
              <div className={s.nodeIcon} >
                <livecloud.icons.SvgIcon href={nodeType.data.icon} size='0.875rem' fill='#fff' />
              </div>
              <div className={s.nodeLabel}>{nodeType.data.label}</div>
            </div>
          </div>
        ))}
      </div>
    </div>
  )
}
