import { useMemo } from 'react'

/**
 * 工具函数
 * @param {any} props
 * @returns {any}
 */
export function usePageUtils({ columns:initColumns, data:initData }) {

  const [ state, setState, getNewState ] = livecloud.useStates({
    // 一些状态变量
    columns: [],
    data:    []
  })

  const actions = useMemo(() => new class {

    // 初始化
    init = async () => {
      setState({
        columns: initColumns ?? [],
        data:    initData ?? []
      })
    }

  }, [])

  livecloud.useCreate(() => actions.init())

  return {
    state,
    actions
  }
}