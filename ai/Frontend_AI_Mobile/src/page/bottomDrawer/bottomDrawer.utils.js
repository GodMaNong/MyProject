import { useMemo } from 'react'
import { request } from 'src/apis'
import { getFormData } from 'src/utils'
import { DETAIL_OPTION, HISTORY_OPTION, MORE_OPTION, ROLE_LIST } from 'src/utils/contants'
import { I18NS } from 'src/utils/i18ns'

export function useBottomDrawerUtils(props) {
  const { icons: { SvgIcon } } = livecloud
  const { handleChangeUserList, handleDeleteRole, bottomType, handleChangeHistory, userArr, currentRole, historyData, handleCloseBottom } = props

  const [ state, setState, getNewState ] = livecloud.useStates({
    // 搜索值
    searchValue:        '',
    // 选择助理的列表数据
    userListArr:        [],
    initUserListArr:    [],
    // 创建助理信息
    creatorInfo:        { picture: '', name: '', description: '' },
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
    anchorEl:       null,
    // 历史对话的操作按钮
    activeOperate:  null,
    // 点击当前列表项操作
    currentOperate: null,
    newName:        '',
    // 打开助理详情弹窗里的删除
    openDetailDel:  false
  })
  const { creatorInfo, initUserListArr, initHistoryListArr } = state
  const { REQUEST_ERROR } = livecloud

  const actions = useMemo(() => new class {
    /** 初始化数据 */
    initData = () => {
      setState({
        userListArr:        userArr,
        initUserListArr:    userArr,
        historyList:        historyData,
        initHistoryListArr: historyData,
        creatorInfo:        bottomType === MORE_OPTION.DETAIL ? currentRole : { picture: '', name: '', description: '' }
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
        initHistoryListArr: newArr,
        searchValue:        ''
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

    /** 搜索 */
    handleSearch = (val) => {
      if (bottomType === MORE_OPTION.HISTORY) {
        const temp = initHistoryListArr.filter((item) => item.title?.includes(val))
        setState({
          searchValue: val,
          historyList: temp
        })
      } else {
        const temp = initUserListArr.filter((item) => item.name?.includes(val))
        setState({
          searchValue: val,
          userListArr: temp
        })
      }

    }

    /** 获取标题 */
    getTitle = () => {
      switch (bottomType) {
        case ROLE_LIST:
          return I18NS.SELECTION_ASSISTANT
        case MORE_OPTION.HISTORY:
          return I18NS.HISTORICAL_DIALOGUE
        case MORE_OPTION.CREATOR:
          return I18NS.CREATION_ASSISTANT
        case MORE_OPTION.DETAIL:
          return I18NS.ASSISTANT_DETAILS
        default:
          return ''
      }
    }

    /** 处理文件选择*/
    handleFileChange = (e) => {
      const file = e.target.files[0]
      if (file) {
        const reader = new FileReader()
        reader.onloadend = () => {
          this.handleCreator({ key: 'picture', value: reader.result })
        }
        reader.readAsDataURL(file)
      }
    };

    /** 创建助理 */
    handleCreator = ({ key, value }) => {
      setState('creatorInfo', { ...creatorInfo, [key]: value })
    }

    /** 点击创建助理界面的确定 */
    handleSubmit = async (data) => {
      if (data?.name?.length <= 0 || data?.description?.length <= 0) return livecloud.tip.warn(data?.name?.length <= 0 ? I18NS.ENTER_NAME : I18NS.ENTER_DESCRIPTION)
      // 将 Base64 转换为 File 对象
      let file = ''
      if (data?.picture?.length > 0) {
        // 增加Base64数据校验
        const base64Data = data.picture.split(',')
        if (base64Data?.length < 2) {
          file = data?.picture
        } else {
          const byteString = atob(data?.picture.split(',')[1])
          const mimeString = data.picture.split(',')[0].split(':')[1].split(';')[0]
          const ab = new ArrayBuffer(byteString.length)
          const ia = new Uint8Array(ab)
          for (let i = 0; i < byteString.length; i++) {
            ia[i] = byteString.charCodeAt(i)
          }
          const blob = new Blob([ ab ], { type: mimeString })
          file = new File([ blob ], 'avatar.png', { type: mimeString })
        }

      }
      const param = getFormData(
        {
          name:        data.name,
          description: data.description,
          operate:     'add',
          file:        file
        }
      )
      const res = await request('/livecloud/ai/role/operate.pagex', param)
      if (res === REQUEST_ERROR) return
      const { roleModels } = res
      const temp = [ initUserListArr?.[0], ...roleModels ]
      // 若成功修改返回到选择用户界面
      setState({
        userListArr:     temp,
        initUserListArr: temp,
        searchValue:     ''
      })
      handleChangeUserList(temp)
      handleCloseBottom()
    }

    /** 助理详情界面的操作 */
    handleDetailOperate = async (type, data) => {
      const { openDetailDel } = getNewState()
      if (type === DETAIL_OPTION.SAVE && (data?.name?.length <= 0 || data?.description?.length <= 0)) return livecloud.tip.warn(data?.name?.length <= 0 ? I18NS.ENTER_NAME : I18NS.ENTER_DESCRIPTION)
      if (!data) {
        setState('openDetailDel', !openDetailDel)
      } else {
        let file = ''
        if (data?.picture?.length > 0) {
          // 增加Base64数据校验
          const base64Data = data.picture.split(',')
          if (base64Data?.length < 2) {
            file = data?.picture
          } else {
            const byteString = atob(data?.picture.split(',')[1])
            const mimeString = data.picture.split(',')[0].split(':')[1].split(';')[0]
            const ab = new ArrayBuffer(byteString.length)
            const ia = new Uint8Array(ab)
            for (let i = 0; i < byteString.length; i++) {
              ia[i] = byteString.charCodeAt(i)
            }
            const blob = new Blob([ ab ], { type: mimeString })
            file = new File([ blob ], 'avatar.png', { type: mimeString })
          }

        }
        const param = type === DETAIL_OPTION.SAVE ? getFormData(
          {
            id:          data.id,
            name:        data.name,
            description: data.description,
            operate:     'update',
            file:        file
          }
        ) : getFormData(
          {
            id:      data.id,
            operate: 'delete'
          }
        )
        const res = await request('/livecloud/ai/role/operate.pagex', param)
        if (res === REQUEST_ERROR) return
        const { roleModels, role } = res
        const temp = [ initUserListArr?.[0], ...roleModels ]
        // 若成功修改返回到选择用户界面
        setState({
          userListArr:     temp,
          creatorInfo:     role,
          initUserListArr: temp,
          searchValue:     ''
        })
        handleDeleteRole(role)
        setState('openDetailDel', false)
        handleChangeUserList(temp)
        handleCloseBottom()
      }
    }

  }, [ props, creatorInfo, initUserListArr ])

  return {
    state,
    actions
  }
}