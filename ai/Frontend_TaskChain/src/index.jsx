import { Children, useState } from 'react'
import { Page } from './page'
import { I18NS } from './utils/i18ns'
import 'src/static/index.css'

export default livecloud.mountedLazyPlugin((props) => {

  const {
    i18ns,
    containerRect = null,
    response: {
      data: {
        data: initData,
        paramConfigList,
        id,
        taskConfigurationPages,
        versionId,
        onlineId,
        url: runUrl
      }
    }
  } = props?.initialValues?.plugin
 
  I18NS.i18ns = i18ns
 
  const data = initData?.length > 0 ? JSON.parse(initData) : null

  // 全局参数变量 用于循环体的查看
  const globalParams = paramConfigList?.map(t => ({
    ...t,
    children: t?.params || []
  }))

  // 所有节点数据
  const tempAllNodes = taskConfigurationPages?.map((t, i) => ({
    ...t,
    id:   t?.name,
    data: {
      handlePositions: (t?.name == 'intentRecognition' || t?.name == 'ifConditionJudge') ? // 意图和条件节点不添加成功节点
        {
          'error': { tip: I18NS.FAILURE, position: 'bottom', x: 50, y: 80 }
        }
        :
        {
          'success': { tip: I18NS.SUCCESS, position: 'bottom', x: 30, y: 80 },
          'error':   { tip: I18NS.FAILURE, position: 'bottom', x: 70, y: 80 }
        }
      ,
      id:      t?.name,
      label:   t?.label,
      icon:    t?.icon,
      operate: t?.operate
    },
    type: 'customPort'
  }))
  // 初始节点
  const noNodesTemp = tempAllNodes?.filter(t => t.nodeType === 0)?.[0]
  const initialNodes = data ? data?.nodes : (
    noNodesTemp ?
      [ {
        id:       noNodesTemp?.name,
        type:     noNodesTemp?.type,
        position: { x: 100, y: 100 },
        data:     {
          ...noNodesTemp?.data,
          handlePositions: {
            'success': { position: 'right', x: 95, y: 45 }
          },
          id: noNodesTemp?.name
        }
      } ]
      :
      [])
  // 初始轨迹
  const initialEdges = data ? data?.edges : []

  const [ allNodes, setAllNodes ] = useState(tempAllNodes)

  return (
    <Page
      initialNodes={initialNodes}
      initialEdges={initialEdges}
      onlineId={onlineId}
      setAllNodes={setAllNodes}
      globalParams={globalParams}
      versionId={versionId}
      linkId={id}
      runUrl={runUrl}
      allNodes={allNodes}
      containerRect={containerRect}
      i18ns={i18ns}
    />
  )
}, {
  depends: [ 'Input', 'Textarea', 'Select', 'MultipleSelect' ]
})