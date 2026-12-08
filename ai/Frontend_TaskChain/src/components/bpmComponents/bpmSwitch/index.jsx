import { useContext, useState } from 'react'
import { Switch, withStyles } from '@livebos/ui'
import { NodeContext } from 'src/utils'

const { LazyPlugin } = livecloud
/**
 * 开关组件
 * @param {*} props 
 * @returns 
 */
export function BpmSwitch(props) {
  const { data, updateSelectedNode, defaultValue } = props

  const { selectedNode } = useContext(NodeContext)

  const tempValue = data ?? defaultValue

  const [ value, setValue ] = useState(parseFloat(tempValue) === 1 ? true : false)

  return <IOSSwitch
    checked={value}
    onChange={() => {
      const result = !value
      setValue(result)
      const newOperate = selectedNode.data.operate?.map(item => {
        if (item.name == props.name) {
          return { ...item, data: result ? '1' : '0' }
        } else {
          return item
        }
      })
      const newData = { ...selectedNode.data, operate: newOperate }
      updateSelectedNode({ ...selectedNode, data: newData })
    }} />
}

const IOSSwitch = withStyles((theme) => ({
  root: {
    width:   42,
    height:  26,
    padding: 0,
    margin:  theme.spacing(1)
  },
  switchBase: {
    padding:     1,
    '&$checked': {
      transform:       'translateX(16px)',
      color:           '#fff',
      backgroundColor: '#fff !important',
      '& + $track':    {
        backgroundColor: '#517CF4',
        opacity:         1,
        border:          'none'
      }
    },
    '&$focusVisible $thumb': {
      color:   '#fff',
      border:  'none',
      outline: 'none'
    }
  },
  thumb: {
    width:           24,
    height:          24,
    border:          'none',
    outline:         'none',
    backgroundColor: '#fff !important'
  },
  track: {
    borderRadius:    26 / 2,
    border:          'none',
    backgroundColor: 'rgba(81,124,244,0.3)',
    opacity:         1,
    transition:      theme.transitions.create([ 'background-color', 'border' ])
  },
  checked:      {},
  focusVisible: {}
}))(({ classes, ...props }) => {
  return (
    <Switch
      focusVisibleClassName={classes.focusVisible}
      disableRipple
      classes={{
        root:       classes.root,
        switchBase: classes.switchBase,
        thumb:      classes.thumb,
        track:      classes.track,
        checked:    classes.checked
      }}
      {...props}
    />
  )
})