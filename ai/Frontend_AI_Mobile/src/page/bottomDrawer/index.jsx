/*eslint-disable*/
import { useEffect } from 'react'
import { ButtonBase, Dialog, DialogActions, DialogContent, DialogTitle, Drawer, Popover } from 'lb-mobile-webui'
import { useBottomDrawerUtils } from './bottomDrawer.utils'
import { CREATOR_ID, DETAIL_OPTION, HISTORY_OPTION, MORE_OPTION, ROLE_LIST } from 'src/utils/contants'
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
  } = props

  // 获取所有状态和操作函数
  const {
    state,
    actions
  } = useBottomDrawerUtils(props)
  const { hoverItem, openDetailDel, newName, currentOperate, activeOperate, historyListBtn, anchorEl, historyList, userListArr, searchValue, creatorInfo } = state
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
                    className={`b-fx ${item.id === CREATOR_ID ? s.listItems : s.listItem}`}
                    onClick={() => handleCloseActor(item)}
                  >
                    {
                      item.id === CREATOR_ID ? <SvgIcon
                        href={item?.icon}
                        size='2.3rem'
                        fill={item.id === CREATOR_ID && 'var(--dark-screen-svg-color,#DAECFF)'}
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
                  <div key={index} className='b-fx' >
                    {
                      item?.check ?
                        <SvgIcon href='#LiveCloud-common-liuchengyiyue' fill='var(--primary-main)' size='.875rem' />
                        :
                        <span className={s.mark} />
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
                    {/* <div className={`b-fx ${s.historyOperateList}`} >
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
                              />
                            </div>
                          )
                        })
                      }
                    </div> */}
                  </div>
                )
              })
            }
            <Dialog open={Boolean(activeOperate)} className={s.aiDialog}>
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
                        <LazyPlugin.SearchInput
                          className={s.searchInput}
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
              <div className={s.uploadBtn}>
                <input
                  type='file'
                  id='uploadInput'
                  onChange={(e) => { !creatorInfo?.system && handleFileChange(e) }} // 添加 change 事件处理
                />
                {
                  !creatorInfo?.system && <SvgIcon
                    href={bottomType === MORE_OPTION.DETAIL ? '#LiveCloud-znzs-zhinengzhuli-bianji' : '#LiveCloud-znzs-zhinengzhuli-tianjia'}
                    size='1.5rem'
                    onClick={() => document.getElementById('uploadInput').click()}
                  />
                }
              </div>
            </div>
            <div className={s.creatorName}>
              <div><span>*</span>{I18NS.ASSISTANT_NAME}</div>
              <LazyPlugin.SearchInput
                className={bottomType === MORE_OPTION.DETAIL && creatorInfo?.system ? s.disabledInput : s.otherSearchInput}
                value={creatorInfo?.name}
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
                    size='1.3rem'
                    fill='var(--primary-main)'
                  />
                </div>
              </div>
              <textarea
                value={creatorInfo?.description}
                disabled={bottomType === MORE_OPTION.DETAIL && !creatorInfo?.system}
                onChange={(val) => !creatorInfo?.system && handleCreator({ key: 'description', value: val.target.value })}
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
                  <>
                    <ButtonBase
                      className={s.cancelBtn}
                      onClick={() => {
                        handleCloseBottom()
                        handleSearch('')
                      }}
                    >
                      {I18NS.PAGE_CANCEL}
                    </ButtonBase>
                    <ButtonBase className={s.btn} onClick={() => handleSubmit(creatorInfo)}>
                      {I18NS.PAGE_CONFIRM}
                    </ButtonBase>
                  </>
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

  return (
    <Drawer
      open={openBottom}
      className={s.aiBottomDrawer}
      anchor='bottom'
      onClose={() => {
        handleCloseBottom()
        handleSearch('')
      }}
    >
      <div className={s.bottomDrawerMask} style={{ height: bottomType === MORE_OPTION.HISTORY ? '57vh' : 'fit-content' }}>
        <div className={`b-fx b-fx-col ${s.bottomDrawerBox}`}>
          <div className={`b-fx ${s.titleArea}`}>
            <div className={s.title}>
              {getTitle()}
            </div>
            {/* <SvgIcon
              href='#LiveCloud-common-guanbi-2'
              size='1.5rem'
              fill='var(--dark-screen-svg-color,#333)'
              onClick={() => {
                handleCloseBottom()
                handleSearch('')
              }}
            /> */}
          </div>
          {
            (bottomType === ROLE_LIST || bottomType === MORE_OPTION.HISTORY) &&
            <LazyPlugin.SearchInput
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
