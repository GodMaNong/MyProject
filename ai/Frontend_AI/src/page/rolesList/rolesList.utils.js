import { useMemo } from 'react'

export function useRolesListUtils({ userArr, handleCloseActor, handleCloseBottom }) {
  const { icons: { SvgIcon } } = livecloud

  const [ state, setState, getNewState ] = livecloud.useStates({
    // 角色列表
    roleList:     userArr,
    // 标签列表
    tagList:      [],
    // 搜索文本
    searchText:   '',
    // 选中的标签（用于 UI 展示高亮，但功能上所有标签初始都选中）
    selectedTags: []
  })
  const { REQUEST_ERROR } = livecloud

  const actions = useMemo(() => new class {

    init = () => {
      // 初始化时所有项都选中
      const temp = userArr?.map(item => ({ ...item, checked: true }))
      const allTagCodes = temp.flatMap(item => item.tagCode)
      const uniqueTags = [ ...new Set(allTagCodes) ]

      setState({
        roleList:     temp,
        tagList:      uniqueTags,
        searchText:   '',
        selectedTags: uniqueTags // 初始所有标签都选中
      })
    }

    handleSearchChange = (val) => {
      const { roleList: originalRoleList, tagList } = getNewState()

      // 根据搜索文本过滤角色列表
      let filteredRoleList
      const initUserArr = userArr?.map(item => ({ ...item, checked: true }))
      if (val === '') {
        // 搜索为空时，恢复所有数据，且所有项都选中
        filteredRoleList = initUserArr
      } else {
        // 有搜索文本时，只显示匹配 name 的项，且这些项都选中
        filteredRoleList = initUserArr
          .filter(item => item.name && item.name.includes(val))
      }

      // 提取当前显示的 roleList 中所有的 tagCode
      const currentDisplayTags = filteredRoleList.flatMap(item => item.tagCode || [])
      const uniqueCurrentTags = [ ...new Set(currentDisplayTags) ]
      
      setState({
        searchText:   val,
        roleList:     filteredRoleList,
        tagList:      uniqueCurrentTags,
        selectedTags: uniqueCurrentTags // 选中的标签就是当前显示的标签
      })
    }

    // 手动切换标签选中状态（如果需要用户可以取消选中某个标签）
    handleTagToggle = (tag) => {
      const { selectedTags, roleList: currentRoleList } = getNewState()
      const newSelectedTags = selectedTags.includes(tag) ? selectedTags.filter(t => t !== tag) : [ ...new Set([ ...selectedTags, tag ]) ]
      const newRoleList = currentRoleList.map(item => ({
        ...item,
        checked: item.tagCode?.some(t => newSelectedTags?.includes(t))
      }))
      setState({
        selectedTags: newSelectedTags,
        roleList:     newRoleList
      })
    }

    // 处理点击角色项
    handleActor = (item) => {
      handleCloseActor(item)
      handleCloseBottom()
      this.init()
    }

  }, [ userArr ])

  livecloud.useCreate(() => {
    actions.init()
  })

  return {
    state,
    actions
  }
}