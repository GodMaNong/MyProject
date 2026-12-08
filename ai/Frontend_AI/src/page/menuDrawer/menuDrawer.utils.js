import { useMemo } from 'react'
import { request } from 'src/apis'
import { getFormData } from 'src/utils'
import { DETAIL_OPTION, HISTORY_OPTION, MORE_OPTION, ROLE_LIST } from 'src/utils/contants'
import { I18NS } from 'src/utils/i18ns'

export function useMenuDrawerUtils(props) {
  const { icons: { SvgIcon } } = livecloud
  const { handleChangeUserList, handleDeleteRole, bottomType, handleChangeHistory, userArr, currentRole, historyData, handleCloseBottom } = props

  const [ state, setState, getNewState ] = livecloud.useStates({
    // 历史对话列表
    historyList:        [],
    initHistoryListArr: [],
    // 历史对话列表的操作按钮
    historyListBtn:     [
      {
        icon: '#LiveCloud-znzs-chongmingming',
        name: I18NS.PAGE_RENAME,
        type: HISTORY_OPTION.RENAME
      },
      {
        icon: '#LiveCloud-znzs-shanchu',
        name: I18NS.PAGE_DELETE,
        type: HISTORY_OPTION.DELETE
      }
    ],
    anchorEl:            null,
    // 历史对话的操作按钮
    activeOperate:       null,
    // 点击当前列表项操作
    currentOperate:      null,
    newName:             '',
    // 点击历史列表项的索引
    currentHistoryIndex: null
  })
  const { creatorInfo, initHistoryListArr } = state
  const { REQUEST_ERROR } = livecloud

  const actions = useMemo(() => new class {
    /** 初始化数据 */
    initData = () => {
      setState({
        historyList:        historyData,
        initHistoryListArr: historyData
      })
    }

    /** 历史列表的操作 */
    handleCloseAnchorEl = () => {
      setState({
        anchorEl: null
      })
    }

    handleAnchorEl = (e, item) => {
      setState({
        anchorEl:       e.currentTarget,
        currentOperate: item
      })
    }

    /** 点击历史操作栏里弹窗的确定按钮 */
    handleHistoryTipSubmit = async ({ activeOperate, currentOperate, newName }) => {
      const param = activeOperate?.type === HISTORY_OPTION.RENAME ? getFormData(
        {
          id:      currentOperate.id,
          title:   newName?.length > 0 ? newName : currentOperate.title,
          operate: 'update'
        }
      )
        : getFormData(
          {
            id:      currentOperate.id,
            operate: 'delete'
          }
        )
      const res = await request('/livecloud/ai/record/operate.pagex', param)
      if (res === REQUEST_ERROR) return
      const { initHistoryListArr } = getNewState()
      const newArr = activeOperate?.type === HISTORY_OPTION.RENAME ?
        initHistoryListArr?.map(item => ({ ...item, title: item.id === currentOperate.id ? (newName?.length > 0 ? newName : item.title) : item.title }))
        :
        initHistoryListArr?.filter(item => item.id !== currentOperate.id)
      setState({
        historyList:        newArr,
        initHistoryListArr: newArr
      })
      handleChangeHistory(newArr)
      this.clearNewName()
      this.handleHistoryOperate(null)
    }

    /** 点击历史操作 */
    handleHistoryOperate = (t, item) => {
      this.handleCloseAnchorEl()
      setState('activeOperate', t)
    }

    /** 清除重命名里的新名称字段 */
    clearNewName = () => {
      setState('newName', '')
    }

    /** 重命名的名称 */
    handleNewListItemName = (val) => {
      setState('newName', val)
    }

    /** 点击历史列表项 */
    handleChoseHistory = (index) => {
      setState('currentHistoryIndex', index)
    }
  }, [ props   ])

  return {
    state,
    actions
  }
}