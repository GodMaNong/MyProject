import { useState } from 'react'
import { ButtonBase } from '@livebos/ui'
import s from './case.module.scss'

const { LazyPlugin, icons: { SvgIcon } } = livecloud

export function Case(props) {
  const { name, defaultValue, updateConfigData, index, placeholder, value: initValue, updateIndex } = props
  const tempValue = initValue ? initValue : (defaultValue ?? [ { name, id: 0, value: '' } ])
  const initData = updateIndex !== null ? tempValue : [ { name, id: 0, value: '' } ]
  const [ value, setValue ] = useState(initData)
  /**
   * 添加case
   */
  const handleAdd = () => {
    const temp = [ ...value, { name, id: value?.length, value: '' } ]
    setValue(temp)
    updateConfigData({ value: temp?.filter(t => t.value?.length > 0), index })
  }

  /**
   * 删除case
   */
  const handleDel = (valueIndex) => {
    const temp = value?.filter((t, i) => i !== valueIndex + 1)
    setValue(temp)
    updateConfigData({ value: temp?.filter(t => t.value?.length > 0), index })
  }

  const onChange = (val, valueIndex) => {
    const newValue = value?.map((t, i) => {
      if (i === valueIndex) {
        return { ...t, value: val }
      }
      return t
    })
    setValue(newValue)
    updateConfigData({ value: newValue?.filter(t => t.value?.length > 0), index })
  }

  return <div className={s.root}>
    <div className={`b-fx ${s.firstItem}`}>
      <LazyPlugin.Input
        className={s.caseInput}
        closeSearch={true}
        placeholder={placeholder}
        value={value[0]?.value ?? ''}
        onChange={(val) => onChange(val, 0)}
      />
      <ButtonBase className={s.delBtn}>
        <SvgIcon href='#LiveCloud-common-jianqu' fill='#fff' size='0.875rem' />
      </ButtonBase>
      <ButtonBase className={s.addBtn} onClick={() => handleAdd()}>
        <SvgIcon href='#LiveCloud-common-tianjia' fill='#fff' size='0.875rem' />
      </ButtonBase>
    </div>
    {
      value?.filter((t, i) => i !== 0)?.map((item, index) => (
        <div key={index} className={s.item}>
          <LazyPlugin.Input
            className={s.caseInput}
            closeSearch={true}
            placeholder={placeholder}
            value={item.value ?? ''}
            onChange={(val) => onChange(val, index + 1)}
          />
          <ButtonBase className={s.delBtn} onClick={() => handleDel(index)}>
            <SvgIcon href='#LiveCloud-common-jianqu' fill='#fff' size='0.875rem' />
          </ButtonBase>
          {/* 占位 */}
          <ButtonBase className={s.hiddenBtn}>
            <SvgIcon href='#LiveCloud-common-tianjia' fill='#fff' size='0.875rem' />
          </ButtonBase>
        </div>
      ))
    }
  </div>
}