/*eslint-disable*/
import { useEffect, useRef } from 'react'
import { ButtonBase, Dialog, DialogActions, DialogContent, DialogTitle, Drawer, Popover } from '@livebos/ui'
import { useBottomDrawerUtils } from './bottomDrawer.utils'
import { CREATOR_ID, DETAIL_OPTION, HISTORY_OPTION, INDEPENDENT, MORE_OPTION, ROLE_LIST } from 'src/utils/contants'
import { I18NS } from 'src/utils/i18ns'
import ROBOT_PNG from 'src/static/image/robot.png'
import s from './bottomDrawer.module.scss'

const { LazyPlugin, icons: { Icon, SvgIcon } } = livecloud

/** 底部弹窗 */
export function BottomDrawer(props) {
  const {
    openBottom,
    handleCloseBottom,
    bottomType,
    handleCloseActor,
    handleClickHistory,
    currentRole,
    type,
    fullScreen,
    width,
    isModal,
    subscribeKey,
    mode,
    isDefaultColorPage
  } = props

  const bottomDrawerRef = useRef(null)
  // 被嵌入到组件的时候的获取父组件宽度 如微应用
  const parentWidth = subscribeKey ? document.getElementById(`livecloud-subscribe-${subscribeKey}-aiDrawArea`)?.offsetWidth : document.getElementById('livecloud-aiDrawArea')?.offsetWidth
  const parentHeight = subscribeKey ? document.getElementById(`livecloud-subscribe-${subscribeKey}-aiDrawArea`)?.offsetHeight : document.getElementById('livecloud-aiDrawArea')?.offsetHeight
  // 获取所有状态和操作函数
  const {
    state,
    actions
  } = useBottomDrawerUtils(props)
  const { openDetailDel, newName, currentOperate, activeOperate, historyListBtn, anchorEl, historyList, userListArr, searchValue, creatorInfo } = state
  const { handleHistoryTipSubmit, handleDetailOperate, clearNewName, handleSubmit, handleNewListItemName, handleHistoryOperate, initData, handleAnchorEl, handleCloseAnchorEl, getTitle, handleCreator, handleFileChange, handleSearch } = actions

  useEffect(() => {
    initData()
  }, [props])

  /** 渲染组件 */
  const renderContent = () => {
    switch (bottomType) {
      case ROLE_LIST:
        return (
          <div className={s.listArea}>
            {
              userListArr.map((item, index) => {
                return (
                  <div
                    key={index}
                    className={`b-fx ${s.listItem}`}
                    style={{
                      background: currentRole?.id === item.id && 'var(--dark-screen-input-bg, #F7F9FC)',
                      color: currentRole?.id === item.id && 'var(--dark-screen-hover-text, var(--primary-main))',
                      borderColor: currentRole?.id === item.id && 'var(--dark-screen-divider,var(--primary-main))'
                    }}
                    onClick={() => handleCloseActor(item)}
                  >
                    {
                      item.id === CREATOR_ID ? <SvgIcon
                        href={item?.icon}
                        size='2.3rem'
                        fill={item.id === CREATOR_ID && '#DAECFF'}
                      />
                        :
                        <div className={s.img}>
                          <img src={item?.picture} />
                        </div>
                    }
                    <div className={`b-ellipsis ${s.itemName}`} title={item.name}>
                      {item.name}
                    </div>
                  </div>
                )
              })
            }
          </div>
        )
      case MORE_OPTION.HISTORY:
        return (
          <div className={s.historyList}>
            {
              historyList?.map((item, index) => {
                return (
                  <div key={index} className='b-fx'>
                    {
                      item?.check &&
                      <SvgIcon href='#LiveCloud-common-liuchengyiyue' fill='#28CE3E' size='1rem' />
                    }
                    <div
                      className={`b-ellipsis ${s.title}`}
                      title={item.title}
                      onClick={() => {
                        handleClickHistory(item)
                        clearNewName()
                      }}
                    >
                      {item.title}
                    </div>
                    <div onClick={(e) => handleAnchorEl(e, item)}>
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
                vertical: 'bottom',
                horizontal: 'right'
              }}
              transformOrigin={{
                vertical: 'top',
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
        )
      case MORE_OPTION.CREATOR:
      case MORE_OPTION.DETAIL:
        return (
          <div className={s.creatorBox}>
            <div className={`b-fx b-j-c ${s.uploadPhoto}`}>
              <div className={s.img}>
                {
                  bottomType === MORE_OPTION.CREATOR && creatorInfo?.picture?.length <= 0 ?
                    <SvgIcon
                      href='#LiveCloud-common-aizhushou'
                      size='5rem'
                    />
                    :
                    <img src={creatorInfo?.picture} />
                }
              </div>
              {/* <div className={s.img}>
                <img src={bottomType === MORE_OPTION.CREATOR ? (creatorInfo?.picture?.length > 0 ? creatorInfo?.picture : ROBOT_PNG) : creatorInfo?.picture} />
              </div> */}
              <div className={s.uploadBtn}>
                <input
                  type='file'
                  id='uploadInput'
                  onChange={(e) => { !creatorInfo?.system && handleFileChange(e) }} // 添加 change 事件处理
                />
                {
                  !creatorInfo?.system && <SvgIcon
                    href={bottomType === MORE_OPTION.DETAIL ? '#LiveCloud-znzs-zhinengzhuli-bianji' : '#LiveCloud-znzs-zhinengzhuli-tianjia'}
                    size='2rem'
                    onClick={() => document.getElementById('uploadInput').click()}
                  />
                }
              </div>
            </div>
            <div className={s.creatorName}>
              <div><span>*</span>{I18NS.ASSISTANT_NAME}</div>
              <LazyPlugin.Input
                value={creatorInfo?.name}
                disabled={bottomType === MORE_OPTION.DETAIL && creatorInfo?.system}
                closeSearch={true}
                onChange={(val) => !creatorInfo?.system && handleCreator({ key: 'name', value: val })}
                placeholder={I18NS.ENTER_ASSISTANT_NAME}
              />
            </div>
            <div className={s.creatorDesc}>
              <div>
                <span>*</span>{I18NS.SET_DESCRIPTION}
                <div className={s.finish}>
                  <SvgIcon
                    href='#LiveCloud-znzs-shedingmiaoshu'
                    size='1.5rem'
                    fill='var(--dark-screen-svg-color,var(--primary-main))'
                  />
                </div>
              </div>
              <LazyPlugin.Textarea
                value={creatorInfo?.description}
                disabled={bottomType === MORE_OPTION.DETAIL && creatorInfo?.system}
                onChange={(val) => !creatorInfo?.system && handleCreator({ key: 'description', value: val })}
                placeholder={I18NS.AN_EXAMPLE}
              />
            </div>
            <div className={s.creatorBtn}>
              {
                bottomType === MORE_OPTION.DETAIL ?
                  !creatorInfo?.system &&
                  <>
                    <ButtonBase className={s.delBtn} onClick={() => handleDetailOperate(DETAIL_OPTION.DELETE)}>{I18NS.PAGE_DELETE}</ButtonBase>
                    <ButtonBase className={s.btn} onClick={() => handleDetailOperate(DETAIL_OPTION.SAVE, creatorInfo)}>{I18NS.PAGE_SAVE}</ButtonBase>
                  </>
                  :
                  <ButtonBase className={s.btn} onClick={() => handleSubmit(creatorInfo)}>
                    {I18NS.PAGE_CONFIRM}
                  </ButtonBase>
              }
            </div>
            <Dialog open={openDetailDel} className={s.aiDialog}>
              <DialogTitle className={s.historyReName}>
                <div>{I18NS.PAGE_DELETE}</div>
                <SvgIcon
                  href='#LiveCloud-common-guanbi-2'
                  size='1.5rem'
                  onClick={() => handleDetailOperate(DETAIL_OPTION.DELETE)}
                />
              </DialogTitle>
              <DialogContent>
                <div className={`b-fx ${s.operateDesc}`}>
                  <SvgIcon href='#LiveCloud-common-tishi' fill='red' size='1.5rem' />
                  {I18NS.CONFIRM_DELETE?.replace('{0}', creatorInfo?.name ?? '')}
                </div>
              </DialogContent>
              <DialogActions className={s.footer}>
                <ButtonBase className={s.cancelBtn} onClick={() => handleDetailOperate(DETAIL_OPTION.DELETE)}>{I18NS.PAGE_CANCEL}</ButtonBase>
                <ButtonBase className={s.submitBtn} onClick={() => handleDetailOperate(DETAIL_OPTION.DELETE, creatorInfo)}>{I18NS.PAGE_CONFIRM}</ButtonBase>
              </DialogActions>
            </Dialog>
          </div >
        )

      default:
        return null
    }
  }

  // 监听openBottom变化，使用setTimeout确保Drawer已渲染
  useEffect(() => {
    if (openBottom) {
      const timer = setTimeout(() => {
        if (bottomDrawerRef.current) {
          // 设置高度为calc(100vh - parentHeight)
          if (bottomDrawerRef.current.style) {
            bottomDrawerRef.current.style.height = parentHeight
            bottomDrawerRef.current.style.top = `calc(100vh - ${parentHeight}px)`
          }
          // 设置子元素第一个div的top样式
          const firstChildDiv = bottomDrawerRef.current.querySelector('div')
          if (firstChildDiv && firstChildDiv.style) {
            firstChildDiv.style.top = `calc(100vh - ${parentHeight}px)`
          }
        } else {
          console.log('bottomDrawerRef仍然为null')
        }
      }, 100)
      return () => clearTimeout(timer)
    }
  }, [openBottom, parentHeight])

  return (
    <Drawer
      open={openBottom}
      className={isModal ? s.modalAiBottomDrawer : s.aiBottomDrawer}
      ref={bottomDrawerRef}
      anchor='bottom'
    >
      <div className={s.bottomDrawerMask} style={{
        width: subscribeKey?.length > 0 ? parentWidth : (type === INDEPENDENT || fullScreen ? '100%' : width),
        height: subscribeKey?.length > 0 ? parentHeight : (parentHeight ? parentHeight : '100vh')
      }}>
        <div
          className={`b-fx b-fx-col ${s.bottomDrawerBox}`}
          style={{ height: subscribeKey?.length > 0 ? '100%' : '35.875rem' }}
        > 
          <div className={`b-fx ${s.titleArea}`}>
            <div className={s.title}>
              {getTitle()}
            </div>
            <SvgIcon
              href='#LiveCloud-common-guanbi-2'
              size='1.5rem'
              fill='var(--dark-screen-svg-color,#333)'
              onClick={() => {
                handleCloseBottom()
                handleSearch('')
              }}
            />
          </div>
          {
            (bottomType === ROLE_LIST || bottomType === MORE_OPTION.HISTORY) &&
            <LazyPlugin.Input
              value={searchValue}
              className={s.search}
              closeSearch={true}
              onChange={handleSearch}
              placeholder={`${bottomType === ROLE_LIST ? I18NS.ENTER_ASSISTANT_NAME : I18NS.SESSION_NAME}`}
            />
          }
          <div className={s.contents}>
            {renderContent(state)}
          </div>
        </div>
      </div>
    </Drawer>
  )
}
