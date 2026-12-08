import { useMemo } from 'react'
import { I18NS } from 'src/utils/i18ns'

/**
 * 工具函数
 * @param {any} props
 * @returns {any}
 */
export function usePageUtils({
  exportType,
  fields,
  count,
  id
}) {

  const [ state, setState, getNewState ] = livecloud.useStates({
    // 导出模式
    exportMode:   [],
    // 范围
    exportScope:  [],
    // 可导出字段
    exportFields: []
  })

  const actions = useMemo(() => new class {

    // 初始化
    init = () => {
      const tempExportMode = exportType.split(';')?.map((item, i) => ({ name: item, check: i === 0 ? true : false }))
      const tempExportScope = [ { name: I18NS.EXPORT_ALL, check: true }, { name: I18NS.EXPORT_SCOPE, check: false, min: 1, max: count, count1: 1, count2: count } ]
      const tempExportFields = [ { name: I18NS.EXPORT_ALL, check: true, children: [] }, { name: I18NS.EXPORT_SELECTED, check: false, children: fields?.map(item => ({ name: item, check: true })) || [] } ]
      setState({
        exportMode:   tempExportMode,
        exportScope:  tempExportScope,
        exportFields: tempExportFields
      })
    }

    // 切换导出模式
    switchExportMode = (index) => {
      const { exportMode } = getNewState()
      setState({
        exportMode: exportMode.map((item, i) => ({ ...item, check: i === index ? true : false }))
      })
    }

    // 切换范围
    switchExportScope = (index, count1 = '', count2 = '') => {
      const { exportScope } = getNewState()
      let data
      if (index === 0) {
        data = exportScope.map((t, i) => ({ ...t, check: index === i ? true : false }))
      } else {
        data = exportScope.map((t, i) => ({ ...t, check: index === i ? true : false }))
      }
      setState({
        exportScope: data
      })
    }

    // 切换范围计数
    switchExportScopeCount = (count, type) => {
      const { exportScope } = getNewState()
      setState({
        exportScope: exportScope.map((t, i) => (i === 1 ? { ...t, [type]: count } : t))
      })
    }

    // 切换可导出字段
    switchExportFields = (index) => {
      const { exportFields } = getNewState()
      let data
      if (index === 0) {
        data = exportFields.map((t, i) => ({ ...t, check: index === i ? true : false }))
      } else {
        data = exportFields.map((t, i) => ({ ...t, check: index === i ? true : false }))
      }

      setState({
        exportFields: data
      })
    }

    // 切换导出的选中字段
    switchExportFieldsCount = (choseChildrenIndex) => {
      const { exportFields } = getNewState()
      setState({
        exportFields: exportFields.map((t, i) => (i === 1 ? { ...t, children: t.children?.map((item, j) => ({ ...item, check: j === choseChildrenIndex ? !item.check : item.check })) || [] } : t))
      })
    }

    // 取消操作
    cancel = () => {
      const dialogTitle = document.querySelector('.lb-MuiDialogTitle-root')
      if (dialogTitle) {
        const closeBtn = dialogTitle?.children?.[2]
        closeBtn.click()
      }
      // 下面方法会导致所有弹窗都关闭 比如普通模式的侧边弹窗
      // livecloud.bridge
      //   .getActiveDialog()
      //   .then(dialog => {
      // dialog.operateCallback({})
      //   })
    }

    // 确定操作
    confirm = () => {
      const { exportMode, exportScope, exportFields } = getNewState()
      const fields = exportFields.filter(item => item.check)?.[0]?.['children'] ?
        exportFields.filter(item => item.check)?.[0]?.['children']?.filter(item => item.check)?.map(child => child.name)?.join(';')
        : ''
      const exportType = exportMode.filter(item => item.check)?.[0]?.['name']
      const startNumber = exportScope.filter(item => item.check)?.[0]?.['count1'] ?? ''
      const endNumber = exportScope.filter(item => item.check)?.[0]?.['count2'] ?? ''

      const url = `${livecloud.basename}/livecloud/ai/data/export.pagex?id=${id}&fields=${fields}&exportType=${exportType}&startNumber=${startNumber}&endNumber=${endNumber}`
      window.open(url)
      this.cancel()
    }
  }, [])

  livecloud.useCreate(() => actions.init())

  return {
    state,
    actions
  }
}