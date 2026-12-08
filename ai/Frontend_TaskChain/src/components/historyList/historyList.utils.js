import { useContext, useMemo } from 'react'
import { request } from 'src/apis'
import {
  useReactFlow
} from 'react-flow-renderer'
import { NodeContext } from 'src/utils'

/**
 * useHistoryList hook
 * @param {any} props
 * @returns {any}
 */
export function useHistoryList({ linkId }) {

  const [ state, setState, getNewState ] = livecloud.useStates({
    // 历史版本
    nodeList:       [],
    // 已上架
    onLineList:     [],
    // 正在编辑
    editList:       [],
    // 加载中
    loading:        true,
    currentVersion: null
  })
  const { REQUEST_ERROR } = livecloud

  const { setExportVersionId, setUpUploadVersionId, setNodes, setEdges } = useContext(NodeContext)

  const actions = useMemo(() => new class {
    init = async () => {
      const res = await request(`/livecloud/operate.pagex?event=taskChain.versionList&id=${linkId}`, '', false)
      if (res === REQUEST_ERROR) return
      const { data } = res
      setState({
        loading:        false,
        currentVersion: data?.id,
        onLineList:     data?.onlineVersion ? (livecloud.isArray(data?.onlineVersion) ? data?.onlineVersion :  [ data?.onlineVersion ]) : [],
        nodeList:       data?.data || [],
        editList:       data?.editVersion ? (livecloud.isArray(data?.editVersion) ? data?.editVersion :  [ data?.editVersion ]) : []
      })
      setExportVersionId(res?.data?.id)
      setUpUploadVersionId(res?.data?.id)
    }

    // 选择版本
    selectVersion = async (version) => {
      const res = await request(`/livecloud/operate.pagex?event=taskChain.version&id=${linkId}&versionId=${version?.value}`)
      if (res === REQUEST_ERROR) return
      const data = res?.data?.data?.length > 0 ? (livecloud.isString(JSON.parse(res?.data?.data).data) ? JSON.parse(JSON.parse(res?.data?.data).data) : JSON.parse(res?.data?.data)) : []
      setEdges(data?.edges || [])
      setNodes(data?.nodes || [])
      setState({
        currentVersion: version?.value
      })
      setExportVersionId(version?.value)
      setUpUploadVersionId(version?.value)
    }
  }, [])

  livecloud.useCreate(() => {
    actions.init()
  })

  return {
    state,
    actions,
    setState
  }
}