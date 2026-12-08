import { useEffect, useRef, useState } from 'react'
import { ButtonBase, Dialog, DialogActions, DialogContent, DialogTitle, Drawer, Popover, Tooltip } from '@livebos/ui'
import { useMenuDrawerUtils } from './menuDrawer.utils'
import { HISTORY_OPTION, PAGE_MODE } from 'src/utils/contants'
import { I18NS } from 'src/utils/i18ns'
import s from './menuDrawer.module.scss'

export const MenuDrawer = (props) => {

  const {
    handleOpenMenu,
    handleGotoColorPage,
    handleClickHistory,
    isModal,
    openMenu,
    subscribeKey,
    setParentState,
    isDefaultColorPage,
    mode
  } = props

  const { LazyPlugin, icons: { SvgIcon } } = livecloud
  // 获取所有状态和操作函数
  const {
    state,
    actions
  } = useMenuDrawerUtils(props)
  const menuDrawerRef = useRef(null)
  // 被嵌入到组件的时候的获取父组件宽度 如微应用
  const parentHeight = subscribeKey ? document.getElementById(`livecloud-subscribe-${subscribeKey}-aiDrawArea`)?.offsetHeight : document.getElementById('livecloud-aiDrawArea')?.offsetHeight

  // 拖拽相关状态
  const [ drawerWidth, setDrawerWidth ] = useState(16) // 单位rem
  const [ isDragging, setIsDragging ] = useState(false)
  const dragStartX = useRef(0)
  const dragStartWidth = useRef(16)

  // 获取所有状态和操作函数
  const { currentHistoryIndex, newName, currentOperate, activeOperate, historyListBtn, anchorEl, historyList } = state
  const { handleChoseHistory, handleHistoryTipSubmit, clearNewName, handleNewListItemName, handleHistoryOperate, initData, handleAnchorEl, handleCloseAnchorEl } = actions

  useEffect(() => {
    initData()
  }, [ props ])

  // 监听openBottom变化，使用setTimeout确保Drawer已渲染
  useEffect(() => {
    if (openMenu && mode === PAGE_MODE.COLOR) {
      const timer = setTimeout(() => {
        if (menuDrawerRef.current) {
          // 设置高度为calc(100vh - parentHeight)
          if (menuDrawerRef.current.style) {
            menuDrawerRef.current.style.height = parentHeight
            menuDrawerRef.current.style.top = `calc(100vh - ${parentHeight}px)`
          }
          // 设置子元素第一个div的top样式
          const firstChildDiv = menuDrawerRef.current.querySelector('div')
          if (firstChildDiv && firstChildDiv.style) {
            firstChildDiv.style.top = `calc(100vh - ${parentHeight}px)`
          }
        } else {
          console.log('menuDrawerRef仍然为null')
        }
      }, 100)
      return () => clearTimeout(timer)
    }
  }, [ openMenu, parentHeight ])

  // 拖拽事件处理
  const handleMouseDown = (e) => {
    e.preventDefault()
    setIsDragging(true)
    dragStartX.current = e.clientX
    dragStartWidth.current = drawerWidth
    document.body.style.userSelect = 'none'
    document.body.style.cursor = 'ew-resize'
  }

  useEffect(() => {
    const handleMouseMove = (e) => {
      if (!isDragging) return

      // 右侧边缘拖拽：向左拖拽宽度减小，向右拖拽宽度增加
      // e.clientX - dragStartX.current 为负值表示向左拖拽，正值表示向右拖拽
      const deltaX = (e.clientX - dragStartX.current) / 16 // 转换为rem (1rem = 16px)
      let newWidth = dragStartWidth.current + deltaX

      // 限制宽度范围 16rem ~ 30rem
      newWidth = Math.max(16, Math.min(30, newWidth))
      setDrawerWidth(newWidth)
      setParentState({ drawerWidth: newWidth })
    }

    const handleMouseUp = () => {
      if (isDragging) {
        setIsDragging(false)
        document.body.style.userSelect = ''
        document.body.style.cursor = ''
      }
    }

    if (isDragging) {
      document.addEventListener('mousemove', handleMouseMove)
      document.addEventListener('mouseup', handleMouseUp)
    }

    return () => {
      document.removeEventListener('mousemove', handleMouseMove)
      document.removeEventListener('mouseup', handleMouseUp)
    }
  }, [ isDragging ])

  return (
    <div
      className={s.drawerContent}
      style={{
        width:      openMenu && mode === PAGE_MODE.COLOR ? `${drawerWidth}rem` : '0',
        border:     openMenu && mode === PAGE_MODE.COLOR ? '1px solid var(--border)' : '0px solid',
        transition: isDragging ? 'none' : 'width 0.5s cubic-bezier(0.34, 1.56, 0.64, 1)'
      }}
    >
      {/* 拖拽手柄 - 右侧边缘 */}
      {openMenu && mode === PAGE_MODE.COLOR && (
        <div
          className={s.resizeHandle}
          onMouseDown={handleMouseDown}
          style={{
            position:        'absolute',
            right:           '-4px',
            top:             0,
            width:           '8px',
            height:          '100%',
            cursor:          'ew-resize',
            zIndex:          100,
            backgroundColor: isDragging ? 'rgba(0, 123, 255, 0.3)' : 'transparent',
            transition:      'background-color 0.2s',
            borderRadius:    '2px'
          }}
          onMouseEnter={(e) => {
            if (!isDragging) {
              e.currentTarget.style.backgroundColor = 'rgba(0, 123, 255, 0.1)'
            }
          }}
          onMouseLeave={(e) => {
            if (!isDragging) {
              e.currentTarget.style.backgroundColor = 'transparent'
            }
          }}
        />
      )}

      <div className={s.drawerHeadArea}>
        <div className={`b-fx ${s.drawerHead}`}>
          <span>{I18NS.INTELLIGENT_ASSISTANT}</span>
          <Tooltip title={I18NS.HIDE_THEEBAR}>
            <SvgIcon href='#LiveCloud-ai-shousuocebianlan' fill='var(--dark-screen-svg-color,#333)' size='1.4rem' onClick={() => handleOpenMenu()} />
          </Tooltip>
        </div>
        <div className={s.drawerOperates}>
          <div onClick={() => handleGotoColorPage()} className={`b-fx ${s.operate}`}>
            <SvgIcon href='#LiveCloud-ai-duihua' fill='var(--dark-screen-svg-color,#333)' size='1rem' />
            {I18NS.START_NEW_CONVERSATION}
          </div>
        </div>
        <div className={s.drawerHistoryTitle}>{I18NS.HISTORICAL_CONVERSATION}</div>
      </div>
      <div className={`b-fx b-fx-col ${s.drawerHistory}`}>
        <div className={s.drawerHistoryList}>
          {
            historyList?.map((item, index) => {
              return (
                <div className={`b-fx ${s.historyItem}`} key={index} style={{ color: currentHistoryIndex === index && 'var(--primary-main' }}>
                  {
                    item?.check &&
                    <SvgIcon href='#LiveCloud-common-liuchengyiyue' fill='#28CE3E' size='1rem' />
                  }
                  <div
                    className={`b-ellipsis ${s.title}`}
                    title={item.title}
                    onClick={() => {
                      handleChoseHistory(index)
                      handleClickHistory(item)
                      clearNewName()
                    }}
                  >
                    {item.title}
                  </div>
                  <div className={s.more} onClick={(e) => handleAnchorEl(e, item)}>
                    <SvgIcon
                      href='#LiveCloud-common-gengduo'
                      size='1.5rem'
                      fill='var(--dark-screen-svg-color,#999)'
                    />
                  </div>

                </div>
              )
            })
          }
          <Popover
            anchorEl={anchorEl}
            className={isModal ? s.modalHistoryPopper : s.historyPopper}
            open={Boolean(anchorEl)}
            onClose={handleCloseAnchorEl}
            anchorOrigin={{
              vertical:   'bottom',
              horizontal: 'right'
            }}
            transformOrigin={{
              vertical:   'top',
              horizontal: 'right'
            }}
          >
            <div className={s.historyOperateList}>
              {
                historyListBtn?.map((j, k) => {
                  return (
                    <div
                      key={k}
                      className={s.item}
                      onClick={() => handleHistoryOperate(j)}
                    >
                      <SvgIcon
                        href={j.icon}
                        size='0.9375rem'
                        fill='var(--dark-screen-svg-color,#999)'
                      />
                      <div className={`b-ellipsis ${s.itemName}`}>{j.name}</div>
                    </div>
                  )
                })
              }
            </div>
          </Popover>
          <Dialog open={Boolean(activeOperate)} className={isModal ? s.modalAiDialog : s.aiDialog}>
            <DialogTitle className={s.historyReName}>
              <div> {activeOperate?.name}</div>
              <SvgIcon
                href='#LiveCloud-common-guanbi-2'
                size='1.5rem'
                onClick={() => handleHistoryOperate(null)}
                fill='var(--dark-screen-svg-color,#333)'
              />
            </DialogTitle>
            <DialogContent>
              {
                activeOperate?.type === HISTORY_OPTION.DELETE ?
                  <div className={`b-fx ${s.operateDesc}`}>
                    <SvgIcon href='#LiveCloud-common-tishi' fill='red' size='1.5rem' />
                    {I18NS.CONFIRM_DELETE?.replace('{0}', currentOperate?.title ?? '')}
                  </div>
                  :
                  <div className={s.renameDialog}>
                    <div className='b-fx'><span>{I18NS.CURRENT_NAME}：</span><div>{currentOperate?.title}</div></div>
                    <div className='b-fx'>
                      <span>{I18NS.NEW_NAME}：</span>
                      <LazyPlugin.Input
                        value={newName}
                        closeSearch={true}
                        onChange={(val) => handleNewListItemName(val)}
                        placeholder={I18NS.ENTER_NEW_NAME}
                      />
                    </div>
                  </div>
              }
            </DialogContent>
            <DialogActions className={s.footer}>
              <ButtonBase className={s.cancelBtn} onClick={() => handleHistoryOperate(null)}>{I18NS.PAGE_CANCEL}</ButtonBase>
              <ButtonBase className={s.submitBtn} onClick={() => handleHistoryTipSubmit({ activeOperate, currentOperate, newName })}>{I18NS.PAGE_CONFIRM}</ButtonBase>
            </DialogActions>
          </Dialog>
        </div>
      </div>
    </div>
  )
}