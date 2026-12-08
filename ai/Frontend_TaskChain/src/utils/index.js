import { I18NS } from './i18ns'

export * from './context'

/** 接口参数转formData */
export const getFormData = (param) => {
  const formData = new FormData()
  Object.keys(param).forEach(key => {
    if (livecloud.isArray(param[key])) {
      param[key]?.forEach(t => {
        formData.append(key, t)
      })
    } else {
      formData.append(key, param[key])
    }
  })
  return formData
}

/** 获取当前节点上游的input和output生成新数组对象 */
export function getUpstreamNodesData(selectedNodeId, nodes, edges, wrapValueWithDollar = false, globalParams) {
  // 1. 构建节点映射
  const nodeMap = new Map(nodes.map(node => [ node.id, node ]))

  // 2. 构建反向依赖图（target -> sources）
  const reverseGraph = new Map()
  edges.forEach(edge => {
    if (!reverseGraph.has(edge.target)) {
      reverseGraph.set(edge.target, [])
    }
    reverseGraph.get(edge.target).push(edge.source)
  })

  // 3. 递归获取上游节点
  const upstreamNodes = new Set()

  function collectUpstream(nodeId) {
    const sources = reverseGraph.get(nodeId) || []
    sources.forEach(sourceId => {
      if (!upstreamNodes.has(sourceId)) {
        upstreamNodes.add(sourceId)
        collectUpstream(sourceId)
      }
    })
  }

  // 从当前节点的上游开始收集（不包含当前节点本身）
  collectUpstream(selectedNodeId)

  // 辅助函数：包装 value 字段
  function wrapValue(item) {
    if (!wrapValueWithDollar) return item

    // 如果是对象且有 value 字段，进行包装
    if (item && typeof item === 'object') {
      const wrapped = { ...item }
      if (wrapped.value !== undefined) {
        wrapped.value = `\${${wrapped.value}}`
      }
      return wrapped
    }
    return item
  }

  // 4. 提取每个节点的 input/output 数据
  const result = []

  for (const nodeId of upstreamNodes) {
    const node = nodeMap.get(nodeId)
    if (!node) continue

    const nodeData = {
      name:     node.data.label,
      children: []
    }

    // 查找 operate 中的 input 字段（type === 11）
    const inputOperate = node.data.operate?.find(op => op.type === 11)
    if (inputOperate && inputOperate.data && inputOperate.data.length > 0) {
      const wrappedData = inputOperate.data.map(wrapValue)?.map(t => ({ ...t, id: node.id }))
      nodeData.children.push(...wrappedData)
    }

    // 查找 operate 中的 output 字段（type === 12）
    const outputOperate = node.data.operate?.find(op => op.type === 12)
    if (outputOperate && outputOperate.data && outputOperate.data.length > 0) {
      const wrappedData = outputOperate.data.map(wrapValue)?.map(t => ({ ...t, id: node.id }))
      nodeData.children.push(...wrappedData)
    }
    // 查找 operate 中的 全局变量 字段（type === 14）
    const globalVariableOperate = node.data.operate?.find(op => op.type === 14)
    if (globalVariableOperate && globalVariableOperate.data && globalVariableOperate.data.length > 0) {
      const description = node?.data?.operate?.find(op => op?.name === 'variableSetting')?.label ?? node.data.label
      const wrappedData = globalVariableOperate.data.map(wrapValue)?.map(t => ({ ...t, id: node.id, value: t.name, description }))
      nodeData.children.push(...wrappedData)
    }
    // 只有当有 children 时才添加
    if (nodeData.children.length > 0) {
      result.push(nodeData)
    }
  }

  // ============ 处理 globalParams（追加到 result 最后面） ============
  // 如果 globalParams 存在且有数据，直接追加到 result 最后面
  if (globalParams && Array.isArray(globalParams) && globalParams.length > 0) {
    // 对 globalParams 进行 value 包装
    const processedGlobalParams = globalParams.map(paramGroup => {
      // 如果 paramGroup 有 children，对每个 child 进行 value 包装
      if (paramGroup.children && Array.isArray(paramGroup.children)) {
        const wrappedChildren = paramGroup.children.map(child => {
          // 如果 wrapValueWithDollar 为 true，对 name 字段进行包装
          if (wrapValueWithDollar && child.name !== undefined) {
            return { ...child, id: paramGroup?.name, value: `\${${child.name}}`, description: child.description ?? child.label }
          }
          return { ...child, id: paramGroup?.name, value: child.name, description: child.description ?? child.label }
        })
        return {
          ...paramGroup,
          name:     paramGroup.label,
          children: wrappedChildren
        }
      }
      return paramGroup
    })

    // 将处理后的 globalParams 追加到 result 最前面
    result.push(...processedGlobalParams)
  }
  // ============ 处理结束 ============

  return result
}

/** 递归函数：为树形数据中的所有节点添加 title 字段 */
export function addTitleToNodes(nodes) {
  if (!nodes || nodes.length === 0) return nodes

  return nodes.map(node => {
    // 创建新对象，添加 title 字段（值为 label）
    const newNode = {
      ...node,
      id:    node.id ?? node?.name,
      title: node.label ?? node?.name
    }

    // 递归处理 children
    if (node.children && node.children.length > 0) {
      newNode.children = addTitleToNodes(node.children)
    }

    return newNode
  })
}

/** 递归函数：为树形数据中的找到对应id生成取出新数组 */
export function findMultipleNodesByIds(treeData, idArray) {
  const result = []

  for (const targetId of idArray) {
    const found = findMultipleNodesByIds(treeData, targetId, [])
    // const found = findNodeById(treeData, targetId, [])
    if (found.length > 0) {
      result.push(found[0])
    }
  }

  return result
}

// 在树形结构中搜索关键字
export function searchNodes(treeData, keyword) {
  if (!keyword || keyword.trim() === '') return []

  const results = []
  const lowerKeyword = keyword.toLowerCase()

  function traverse(nodes, path = []) {
    for (const node of nodes) {
      const currentPath = [ ...path, node ]

      // 检查当前节点是否匹配（按名称、值、描述）
      const isMatch =
        (node.name && node.name.toLowerCase().includes(lowerKeyword)) ||
        (node.value && node.value.toLowerCase().includes(lowerKeyword)) ||
        (node.description && node.description.toLowerCase().includes(lowerKeyword))

      if (isMatch) {
        results.push({
          node: node,
          path: currentPath
        })
      }

      // 递归搜索子节点
      if (node.children && node.children.length > 0) {
        traverse(node.children, currentPath)
      }
    }
  }

  traverse(treeData)
  return results
}
/** 递归函数：为树形数据中的所有节点添加 label,value 字段
 * util:是否显示成${}包裹
 * notAllowUtilLayer:不允许添加 util 层级
 */
export function addLabelValueToNodes(nodes, util, layer = 0, notAllowUtilLayer) {
  if (!nodes || nodes.length === 0) return nodes

  return nodes.map((node, index) => {
    // 创建新对象，添加 title 字段（值为 label）
    const newNode = {
      ...node,
      value: (layer !== notAllowUtilLayer && util) ? '${' + (node?.value ?? node?.name) + '}' : (node?.value ?? node?.name),
      label: (layer !== notAllowUtilLayer && util) ? '${' + (node?.name) + '}' : node?.name
    }

    // 递归处理 children
    if (node.children && node.children.length > 0) {
      newNode.children = addLabelValueToNodes(node.children, util, layer + 1, notAllowUtilLayer)
    }

    return newNode
  })
}

/** 根据意图或者条件添加handlePositions */
export const generateHandlePositions = (nodeData, containerWidth = 100) => {
  // 判断是否为意图识别节点
  // if (nodeData?.data?.id !== 'intentRecognition') {
  //   return nodeData?.data?.handlePositions || {}
  // }
  const type = nodeData?.data?.id === 'intentRecognition' ? 'intention' : nodeData?.data?.id === 'ifConditionJudge' ? 'condition' : ''

  // 获取 intention 的 data 长度
  const intentionItem = nodeData.data.operate?.find(item => item.name === type)
  const intentionDataLength = intentionItem?.data?.length || 0

  // 边距（左右留白）
  const padding = 5
  const availableWidth = containerWidth - (padding * 2)

  // 总连接点数量 = success + error + 意图数量
  const totalHandles = 2 + intentionDataLength

  // 平均分配间距
  const step = availableWidth / (totalHandles - 1)

  // 动态生成所有连接点
  const handlePositions = {}

  // success 和 error 固定在前两个位置
  const handleNames = [ 'error', ...Array.from({ length: intentionDataLength }, (_, i) => i + 1) ]

  handleNames.forEach((name, index) => {
    const x = padding + (index * step)
    handlePositions[name] = {
      position: 'bottom',
      label:    String(name),
      tip:      name === 'success' ? I18NS.SUCCESS : name === 'error' ? I18NS.FAILURE : intentionItem?.data[name - 1]?.[0]?.['value'],
      x:        Math.round(x),
      y:        80  // y 坐标可以也动态计算，或者保持固定
    }
  })

  return handlePositions
}

/** 处理初始nodes将所以节点里operate的output里value都添加随机值当做默认值，避免空值导致的错误 */
export const getDefaultValue = (nodes) => {
  return nodes?.map(item => {
    if (item?.data && item?.data?.operate) {
      const _operate = item?.data?.operate?.map(t => {
        if (t?.name === 'output') {
          return {
            ...t,
            data: t?.data?.map(j => ({
              ...j,
              value: j?.value?.length > 0 ? j?.value : j.name + '_' + Math.random().toString(36).substring(2, 8)
            }))
          }
        } else {
          return t
        }
      })
      return { ...item, data: { ...item.data, operate: _operate } }
    } else {
      return item
    }
  })
}

/** 递归函数：通过id删除对应节点 */
export function deleteNodeById(tree, nodeId) {
  if (!tree || tree.length === 0) return []

  return tree
    .map((node) => {
      // 如果是目标节点，直接返回 null 丢弃
      if (node?.id === nodeId) {
        return null
      }
      // 如果有子节点，递归处理并创建新对象，而不是修改原对象
      const newChildren = node.children?.length > 0
        ? deleteNodeById(node.children, nodeId)
        : []

      // 返回新对象，不影响原数据
      return {
        ...node,
        children: newChildren
      }
    })
    .filter(item => item !== null)
}

/** 递归函数：通过id对应节点给对象赋值 */
export function setValueToNodeById(tree, nodeId, value, type) {
  if (!tree || tree.length === 0) return []

  return tree
    .map((node) => {
      // 如果是目标节点，直接返回 null 丢弃
      if (node?.id === nodeId) {
        return { ...node, [type]: value }
      }
      // 如果有子节点，递归处理并创建新对象，而不是修改原对象
      const newChildren = node.children?.length > 0
        ? setValueToNodeById(node.children, nodeId, value, type)
        : []

      // 返回新对象，不影响原数据
      return {
        ...node,
        children: newChildren
      }
    })
}

/** 通过visibleWhen判断当前组件是否显示 */
export function processVisibleWhen(operate) {
  if (!operate) return operate

  return operate.map(item => {
    let processedItem = { ...item }

    if (item.visibleWhen) {
      const condition = item.visibleWhen
      // 解析条件表达式，例如 ${outputClientSide} == 1
      const match = condition.match(/\$\{([^}]+)\}\s*==\s*(.+)/)
      if (match) {
        const fieldName = match[1].trim()
        const expectedValue = match[2].trim()

        // 在 operate 数组中查找对应的字段
        const targetField = operate.find(f => f.name === fieldName)
        if (targetField) {
          let actualValue = null

          // 获取字段的实际值
          if (targetField.data) {
            if (typeof targetField.data === 'object' && targetField.data.value !== undefined) {
              actualValue = targetField.data.value
            } else {
              actualValue = targetField.data
            }
          } else if (targetField.defaultValue !== undefined) {
            actualValue = targetField.defaultValue
          }

          // 判断条件是否满足
          let conditionMet = false
          if (actualValue !== null && actualValue !== undefined) {
            // 比较值（处理字符串和数字的比较）
            if (expectedValue.startsWith('"') && expectedValue.endsWith('"')) {
              // 字符串比较
              conditionMet = String(actualValue) === expectedValue.slice(1, -1)
            } else {
              // 数字比较
              conditionMet = Number(actualValue) === Number(expectedValue)
            }
          }

          // 添加 visible 字段来控制显示
          processedItem.visible = conditionMet
          processedItem._conditionResult = conditionMet // 可选：调试用
        }
      }
    }

    return processedItem
  })
}

export function processOutputField(operate) {
  if (!operate) return operate

  return operate.map(item => {
    if (item.name === 'output') {
      return {
        ...item,
        data: item.data.map(t => ({
          ...t,
          value: t?.value?.length > 0 ? (t?.value?.includes('_') ? t?.value : t.value + '_' + Math.random().toString(36).substring(2, 8)) : t.name + '_' + Math.random().toString(36).substring(2, 8)
        }))
      }
    }
    return item
  })
}