import { useContext, useMemo } from 'react'
import { request } from 'src/apis'
import { getFormData, NodeContext } from 'src/utils'

/**
 * useCustomControlsUtils hook
 * @param {any} props
 * @returns {any}
 */
export function useCustomControlsUtils({ linkId, exportVersionId }) {

  const [ state, setState, getNewState ] = livecloud.useStates({
    isFullscreen:      false,
    // 是否点击了适屏按钮
    isFitViewDisabled: false
  })
  const { REQUEST_ERROR } = livecloud

  const { setOnlineId, uploadVersionId, setUpUploadVersionId, setRunDrawerType, setOpen, setFlowKey, setNodes, setEdges, setExportVersionId } = useContext(NodeContext)

  const actions = useMemo(() => new class {
    // 处理全屏状态变化
    handleFull(status) {
      setState({
        isFullscreen: status
      })
    }

    // 全屏功能
    handleFullscreen = () => {
      // 获取整个 React Flow 容器（包含控件、小地图等所有元素）
      const flowContainer = document.querySelector('#task-chain-root')

      if (!flowContainer) {
        console.warn('未找到流程图容器')
        return
      }

      if (!document.fullscreenElement) {
        // 进入全屏
        if (flowContainer.requestFullscreen) {
          flowContainer.requestFullscreen()
        } else if (flowContainer.webkitRequestFullscreen) {
          flowContainer.webkitRequestFullscreen()
        } else if (flowContainer.msRequestFullscreen) {
          flowContainer.msRequestFullscreen()
        }
        this.handleFull(true)
      } else {
        // 退出全屏
        if (document.exitFullscreen) {
          document.exitFullscreen()
        } else if (document.webkitExitFullscreen) {
          document.webkitExitFullscreen()
        } else if (document.msExitFullscreen) {
          document.msExitFullscreen()
        }
        this.handleFull(false)
      }
    }

    // 适屏功能 - 自动调整视图适应所有节点
    handleFitView = ({ fitView }) => {
      setState({
        isFitViewDisabled: true
      })
      fitView({
        padding:            0.1, // 添加10%的边距
        duration:           800, // 动画持续时间
        includeHiddenNodes: false // 不包含隐藏节点
      })
    }

    // 解禁适屏按钮
    handleFitViewDisabled = () => {
      setState({
        isFitViewDisabled: false
      })
    }

    // 锁定/解锁功能
    handleLockToggle = ({ isLocked, setIsLocked }) => {
      setIsLocked(!isLocked)
    }

    // 试运行 
    handleRun = ({ nodes }) => {
      setRunDrawerType(true)
      setOpen(true)
    }

    // 保存 请求接口传入界面新上nodes 保存到数据库
    handleSave = async ({ nodes, edges }) => {
      const param = getFormData(
        {
          event: 'taskChain.save',
          id:    linkId,
          data:  JSON.stringify({ nodes, edges })
        })
      const res = await request('/livecloud/operate.pagex', param)
      if (res === REQUEST_ERROR) return
      livecloud.tip.info(res.msg)
      setUpUploadVersionId(res.data.versionId)
      setExportVersionId(res.data.versionId)
    }

    /** 导入 */
    handleImport = async (event) => {
      const file = event.target.files?.[0]
      if (!file) return
      const param = getFormData(
        {
          id: linkId,
          file
        })
      const res = await request('/livecloud/aiController/taskChain/import.pagex', param)
      if (res === REQUEST_ERROR) return

      const { data: initData, versionId } = res.data
      const data = initData?.length > 0 ? JSON.parse(initData) : null

      // ✅ 确保创建新的数组引用
      const Nodes = data?.nodes ? [ ...data.nodes ] : []
      const Edges = data?.edges ? [ ...data.edges ] : []

      setExportVersionId(versionId)
      setUpUploadVersionId(versionId)
      setNodes(() => Nodes)
      setEdges(() => Edges)
      setFlowKey(prev => prev + 1)
      // 清空文件 input
      event.target.value = ''
    }

    /** 导出 */
    handleExport = async ({ nodes, edges }) => {
      const url = `${livecloud.basename}/livecloud/aiController/taskChain/export.pagex?id=${linkId}&versionId=${exportVersionId}`
      window.open(url)
    }

    /** 上架 */
    handleUpload = async ({ nodes, edges }) => {
      const param = getFormData(
        {
          event:     'taskChain.upVersion',
          id:        linkId,
          versionId: uploadVersionId
        })
      const res = await request('/livecloud/operate.pagex', param)
      if (res === REQUEST_ERROR) return
      livecloud.tip.info(res.msg)
      setUpUploadVersionId(res.data.id)
      setOnlineId(res.data.onlineId)
    }
  }, [])

  return {
    state,
    actions,
    setState
  }
}