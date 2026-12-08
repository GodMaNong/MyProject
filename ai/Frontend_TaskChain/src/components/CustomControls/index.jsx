import { useEffect, useContext, useState } from 'react'
import { ButtonBase, Tooltip } from '@livebos/ui'
import {
  useReactFlow,
  useViewport // 新增：获取视口状态
} from 'react-flow-renderer'
import { AddNodeControls } from '../addNodeControls'
import { useCustomControlsUtils } from './customControls.utils'
import { HistoryList } from '../historyList'
import { I18NS } from 'src/utils/i18ns'
import { NodeContext } from 'src/utils'
import s from './customControls.module.scss'

const { icons: { SvgIcon } } = livecloud

/** 自定义 Control 组件 */
export function CustomControls(props) {
  const { isLocked, setIsLocked, nodes, edges } = props

  const { onlineId, setUpUploadVersionId, uploadVersionId } = useContext(NodeContext)

  const { zoomIn, zoomOut, fitView, getZoom } = useReactFlow()
  // 获取视口状态（包含缩放级别）
  const viewport = useViewport()

  const { state, actions } = useCustomControlsUtils({ ...props })

  const { isFullscreen, isFitViewDisabled } = state
  const [ showHistoryTooltip, setShowHistoryTooltip ] = useState(false)

  const { handleFitViewDisabled, handleUpload, handleFullscreen, handleFitView, handleFull, handleLockToggle, handleAddNode, handleRun, handleSave, handleExport, handleImport } = actions

  // 获取当前缩放级别
  const currentZoom = viewport.zoom || 1

  // 定义缩放范围（根据实际需求调整）
  const MIN_ZOOM = 0.25  // 最小缩放
  const MAX_ZOOM = 2.0   // 最大缩放

  // 判断按钮是否禁用
  const isZoomInDisabled = currentZoom >= MAX_ZOOM
  const isZoomOutDisabled = currentZoom <= MIN_ZOOM

  // 监听全屏状态变化
  useEffect(() => {
    const handleFullscreenChange = () => {
      handleFull(!!document.fullscreenElement)
    }

    document.addEventListener('fullscreenchange', handleFullscreenChange)
    document.addEventListener('webkitfullscreenchange', handleFullscreenChange)
    document.addEventListener('msfullscreenchange', handleFullscreenChange)

    return () => {
      document.removeEventListener('fullscreenchange', handleFullscreenChange)
      document.removeEventListener('webkitfullscreenchange', handleFullscreenChange)
      document.removeEventListener('msfullscreenchange', handleFullscreenChange)
    }
  }, [])

  return (
    <div className={`b-fx ${s.customControls}`} onMouseLeave={() => setShowHistoryTooltip(false)}>
      {/* 放大 - 添加禁用状态 */}
      <ButtonBase
        className={s.controlBtn}
        onMouseEnter={() => showHistoryTooltip && setShowHistoryTooltip(false)}
        onClick={() => {
          zoomIn()
          isFitViewDisabled && handleFitViewDisabled({ isFitViewDisabled: false })
        }}
        disabled={isZoomInDisabled} // 添加disabled属性
        style={{ opacity: isZoomInDisabled ? 0.5 : 1, cursor: isZoomInDisabled ? 'not-allowed' : 'pointer' }} // 视觉反馈
      >
        <SvgIcon size='0.875rem' fill='#fff' href='#LiveCloud-common-tianjia' />
        {I18NS.PAGE_ZOOM_IN}
      </ButtonBase>

      {/* 缩小 - 添加禁用状态 */}
      <ButtonBase
        className={s.controlBtn}
        onMouseEnter={() => showHistoryTooltip && setShowHistoryTooltip(false)}
        onClick={() => {
          zoomOut()
          isFitViewDisabled && handleFitViewDisabled()
        }}
        disabled={isZoomOutDisabled}
        style={{ opacity: isZoomOutDisabled ? 0.5 : 1, cursor: isZoomOutDisabled ? 'not-allowed' : 'pointer' }} // 视觉反馈
      >
        <SvgIcon size='0.875rem' fill='#fff' href='#LiveCloud-common-jianqu' />
        {I18NS.PAGE_ZOOM_OUT}
      </ButtonBase>

      {/* 适屏按钮 - 添加禁用状态 */}
      <ButtonBase
        className={s.controlBtn}
        onMouseEnter={() => showHistoryTooltip && setShowHistoryTooltip(false)}
        onClick={() => handleFitView({ fitView })}
        disabled={isFitViewDisabled}
        style={{ opacity: isFitViewDisabled ? 0.5 : 1, cursor: isFitViewDisabled ? 'not-allowed' : 'pointer' }} // 视觉反馈
      >
        <SvgIcon size='0.875rem' fill='#fff' href='#LiveCloud-common-zuidahua1' />
        {I18NS.PAGE_FIT_SCREEN}
      </ButtonBase>

      {/* 其他按钮保持不变... */}
      {/* 全屏按钮 */}
      <ButtonBase
        className={`${s.controlBtn} `}
        onClick={handleFullscreen}
        onMouseEnter={() => showHistoryTooltip && setShowHistoryTooltip(false)}
      >
        <SvgIcon size='0.875rem' fill='#fff' href='#LiveCloud-common-web' />
        {isFullscreen ? I18NS.EXIT_FULLSCREEN : I18NS.PAGE_FULLSCREEN}
      </ButtonBase>
      {/* 锁定 */}
      <ButtonBase
        className={`${s.controlBtn}`}
        onClick={() => handleLockToggle({ isLocked, setIsLocked })}
        onMouseEnter={() => showHistoryTooltip && setShowHistoryTooltip(false)}
      >
        <SvgIcon size='0.875rem' fill='#fff' href='#LiveCloud-common-mima' />
        {isLocked ? I18NS.LOCKED : I18NS.LOCK}
      </ButtonBase>
      {/* 添加节点 */}
      <Tooltip
        title={<AddNodeControls {...props} />}
        interactive
        arrow
        classes={{
          tooltip: s.customTooltip,
          arrow:   s.customTooltipArrow
        }}
      >
        <ButtonBase className={`${s.controlBtn} `} onMouseEnter={() => showHistoryTooltip && setShowHistoryTooltip(false)} >
          <SvgIcon size='0.875rem' fill='#fff' href='#LiveCloud-common-tianjia1' />
          {I18NS.ADD_NODE}
        </ButtonBase>
      </Tooltip>

      {/* 试运行 */}
      <ButtonBase
        className={`${s.controlBtn}`}
        onClick={() => handleRun({ nodes })}
        onMouseEnter={() => showHistoryTooltip && setShowHistoryTooltip(false)}
      >
        <SvgIcon size='0.875rem' fill='#fff' href='#LiveCloud-common-xiangyoujiantou2' />
        {I18NS.TRIAL_RUN}
      </ButtonBase>
      {/* 保存 */}
      <ButtonBase
        className={`${s.controlBtn}`}
        onClick={() => handleSave({ nodes, edges })}
        onMouseEnter={() => showHistoryTooltip && setShowHistoryTooltip(false)}
      >
        <SvgIcon size='0.875rem' fill='#fff' href='#LiveCloud-common-baocun' />
        {I18NS.SAVE}
      </ButtonBase>
      {/* 上架 */}
      <ButtonBase
        className={`${s.controlBtn}`}
        onClick={() => onlineId !== uploadVersionId && handleUpload({ nodes, edges })}
        onMouseEnter={() => showHistoryTooltip && setShowHistoryTooltip(false)}
      >
        <SvgIcon size='0.875rem' fill='#fff' href='#LiveCloud-common-baocun' />
        {onlineId === uploadVersionId ? I18NS.LISTED : I18NS.LISTING}
      </ButtonBase>
      {/* 历史版本 */}
      <Tooltip
        title={<HistoryList {...props} setShowHistoryTooltip={setShowHistoryTooltip} />}
        interactive
        arrow
        open={showHistoryTooltip} // 控制显示
        onOpenChange={setShowHistoryTooltip} // 控制状态变化
        classes={{
          tooltip: s.customTooltip,
          arrow:   s.customTooltipArrow
        }}
      >
        <ButtonBase className={`${s.controlBtn} `} onMouseEnter={() => setShowHistoryTooltip(true)}>
          <SvgIcon size='0.875rem' fill='#fff' href='#LiveCloud-common-tianjia1' />
          {I18NS.HISTORY_VERSION}
        </ButtonBase>
      </Tooltip>
      {/* 导入 */}
      <ButtonBase
        className={`${s.controlBtn}`}
        onClick={() => document.getElementById('aiTaskChainUploadFile').click()}
        onMouseEnter={() => showHistoryTooltip && setShowHistoryTooltip(false)}
      >
        <SvgIcon size='0.875rem' fill='#fff' href='#LiveCloud-common-daochu-2' />
        {I18NS.IMPORT}
        <input
          type='file'
          id='aiTaskChainUploadFile'
          onChange={handleImport}
        />
      </ButtonBase>
      {/* 导出 */}
      <ButtonBase
        className={`${s.controlBtn}`}
        onClick={() => handleExport({ nodes, edges })}
        onMouseEnter={() => showHistoryTooltip && setShowHistoryTooltip(false)}
      >
        <SvgIcon size='0.875rem' fill='#fff' href='#LiveCloud-common-daochu' />
        {I18NS.EXPORT}
      </ButtonBase>
    </div>
  )
}