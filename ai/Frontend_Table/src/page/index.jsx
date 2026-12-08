import { usePageUtils } from './page.utils'
import s from './page.module.scss'

export function Page(props) {
  
  const {
    state,
    actions
  } = usePageUtils(props)

  const { columns, data } = state
 
  return (
    <div className={s.root}>
      <table>
        <thead>
          {
            columns.map((item, index) => (
              <th
                key={index}
                style={{
                  width:     item.width,
                  textAlign: item?.titleAlign ?? 'center'
                }}
              >
                {item.title}
              </th>
            ))
          }
        </thead>
        <tbody>
          {
            data.map((item, index) => (
              <tr key={index}>
                {
                  columns.map((column, i) => (
                    <td
                      key={`${index}-${i}`}
                      style={{
                        width:     column.width,
                        textAlign: column?.contentAlign ?? 'center'
                      }}
                    >
                      {item[column.key]}
                    </td>
                  ))
                }
              </tr>
            ))
          }
        </tbody>
      </table>
    </div>
  )
}