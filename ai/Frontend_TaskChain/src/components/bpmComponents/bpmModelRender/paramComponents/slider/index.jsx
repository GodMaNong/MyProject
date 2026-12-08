import { useEffect, useState } from 'react'
import { Slider } from '@livebos/ui'
import s from './slider.module.scss'
import { I18NS } from 'src/utils/i18ns'

const { LazyPlugin } = livecloud
export function Sliders(props) {
  const { accuracy, max, min, defaultValue, updateConfigData, index, value: initValue = 0 } = props

  const [ value, setValue ] = useState(initValue ? parseFloat(initValue) : parseFloat(defaultValue))
  
  // 根据 accuracy 计算步长
  const getStep = () => {
    const acc = parseInt(accuracy) || 0
    return Math.pow(10, -acc) // 0->1, 1->0.1, 2->0.01, 3->0.001
  }

  const handleSliderChange = (event, newValue) => {
    setValue(newValue)
    updateConfigData({ value: newValue, index })
  }

  const handleInputChange = (val) => {
    // 处理空值
    if (val === '' || val === null || val === undefined) {
      // 可以保持原值，或者设为最小值
      setValue(parseFloat(min))
      updateConfigData({ value: parseFloat(min), index })
      return
    }

    const num = parseFloat(val)

    // 检查是否为有效数字
    if (isNaN(num)) {
      livecloud.tip.error(I18NS.PLEASE_INPUT_VALID_NUMBER)
      return
    }

    // 检查范围
    if (num < parseFloat(min)) {
      setValue(parseFloat(min))
      updateConfigData({ value: parseFloat(min), index })
    } else if (num > parseFloat(max)) {
      setValue(parseFloat(max))
      updateConfigData({ value: parseFloat(max), index })
    } else {
      setValue(num)
      updateConfigData({ value: num, index })
    }
  }
 
  return (
    <div className={`b-fx ${s.root}`}>
      <Slider
        min={parseFloat(min)}
        max={parseFloat(max)}
        value={value ?? 0}
        step={getStep()}
        onChange={handleSliderChange}
        aria-labelledby='input-slider'
      />
      <LazyPlugin.Input
        closeSearch={true}
        allowClear={false}
        value={value}
        onChange={(val) => handleInputChange(val)}
      />
    </div>
  )
}