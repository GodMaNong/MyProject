import s from './bpmInputVariable.module.scss'

/** 输入变量控件 */
export function BpmInputVariable(props) {

  const { data } = props

  return <div className={`b-fx b-fx-col ${s.root}`}>
    {data?.map((item, index) => (
      <div key={index} className={`b-fx ${s.item}`}>
        <div className={s.name}>
          <span className={s.circle} />
          <span className={s.nameText}> {item?.name}</span>
        </div>
        <div className={s.description}> {item?.description}</div>
      </div>
    ))}
  </div>
}