import { useMemo } from 'react'

/**
 * 工具函数
 * @param {any} props
 * @returns {any}
 */
export function usePageUtils(props) {

  const [ state, setState, getNewState ] = livecloud.useStates({
    // 一些状态变量
  })

  const actions = useMemo(() => new class {

    // 初始化
    init = async () => {

    }

  }, [])

  livecloud.useCreate(() => actions.init())

  return {
    state,
    actions
  }
}