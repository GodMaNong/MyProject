import { useContext } from 'react'
import {
  Handle,
  Position
} from 'react-flow-renderer'
import { NodeContext } from 'src/utils'
import { I18NS } from 'src/utils/i18ns'
import s from './customPortNode.module.scss'

export function CustomPortNode(props) {
  const { data, id, dragging } = props
  const { selectedNode } = useContext(NodeContext)
  const defaultHandlePositionArr = [ { tip: I18NS.SUCCESS, positionType: 'success', position: 'right', x: 30, y: 50 }, { tip: I18NS.FAILURE,  positionType: 'error', position: 'right', x: 70, y: 50 } ]
  const handlePositionsArr = data?.handlePositions && Object.keys(data?.handlePositions)?.length > 0 ? Object.keys(data?.handlePositions)?.map(t => ({ positionType: t, ...data?.handlePositions[t] })) : defaultHandlePositionArr
  /**
   * 处理source handle的样式
   * @param {*} type 
   * @returns 
   */
  const handleSourceStyle = (type) => {
    switch (type) {
      case 'success':
        return { background: '#22d928', border: '2px solid #22d928' }
      case 'error':
        return { background: '#d94422', border: '2px solid #d94422' }
      case 'else':
        return { background: '#D88C20', border: '2px solid #D88C20' }
      default:
        return {
          background: '#22d928',
          border:     '2px solid #22d928'
        }
    }
  }
  const noShowLabel = [ 'success', 'error', 'else' ]
  
  return (
    <div
      className={`${s.customNode} ${selectedNode?.selected && !dragging && selectedNode?.id === id ? s.selected : ''}`}
      style={{ ...data?.style }}
    >
      {
        data?.id !== 'start' && <Handle
          type='target'
          position={Position.Top}
          className={s.handleTarget}
        />
      }
      <div className={`b-fx ${s.content}`} >
        <livecloud.icons.SvgIcon href={data?.icon} size='1rem' />
        <span>{data.label}</span>
      </div>
      {
        data?.id !== 'terminate'  && handlePositionsArr?.map((t, i) => (
          <Handle
            key={i}
            type='source'
            position={t?.position}
            id={`out${i + 1}`}
            className={`${s.handleSource} ${data?.id === 'ifConditionJudge' && s.specialHandleSource}`}
            title={t?.tip ? t.tip : (t.label ?? t.positionType)  }
            style={{ color: '#fff', left: `${t.x}%`, top: `${t.y}%`, ...handleSourceStyle(t.positionType) }}
          >
            {t?.label ? (noShowLabel.includes(t.label) ? '' : t.label) : ''}
          </Handle>
        ))
      }
    </div>
  )
}