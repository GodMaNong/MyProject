import { Radio, Checkbox } from '@livebos/core'
import { usePageUtils } from './page.utils'
import { I18NS } from 'src/utils/i18ns'
import s from './page.module.scss'
import { ButtonBase } from '@livebos/ui'

const { LazyPlugin } = livecloud

export function Page(props) {

  const {
    state,
    actions
  } = usePageUtils(props)

  const { exportMode, exportScope, exportFields } = state
  const { cancel, confirm, switchExportMode, switchExportScope, switchExportFields, switchExportScopeCount, switchExportFieldsCount } = actions
 
  return (
    <div className={s.root}>
      <div className={`b-fx b-fx-col ${s.exportContentArea}`}>
        {/* 导出模式选择 */}
        <div className={`b-fx ${s.exportModeArea}`}>
          <div className={`lb-MuiFormLabel-root ${s.exportLabelRoot}`}>
            <div className={`lb-LBColumnLabel-content b-fx ${s.exportLabel}`}>
              <span>*</span>
              <span className='lb-LBLabelText-root'>{I18NS.EXPORT_MODE}:</span>
            </div>
          </div>
          <div className={`b-fx ${s.exportModeColumn}`}>
            {exportMode.map((item, index) => (
              <div key={index} >
                <Radio
                  checked={item.check}
                  onClick={() => switchExportMode(index)}
                />
                {item.name}
              </div>
            ))}
          </div>
        </div>
        {/* 导出范围选择 */}
        <div className={`b-fx ${s.exportScopeArea}`}>
          <div className={`lb-MuiFormLabel-root ${s.exportLabelRoot}`}>
            <div className={`lb-LBColumnLabel-content  b-fx ${s.exportLabel}`}>
              <span>*</span>
              <span className='lb-LBLabelText-root'>{I18NS.EXPORT_SCOPE}:</span>
            </div>
          </div>
          <div className={`b-fx ${s.exportScopeColumn}`}>
            {exportScope.map((item, index) => (
              <div key={index} >
                <Radio
                  checked={item.check}
                  onClick={() => switchExportScope(index)}
                />
                {item.name}
              </div>
            ))}
          </div>
          {
            exportScope?.[1]?.check && <div className={`b-fx ${s.exportScopeCount}`}>
              <LazyPlugin.Input
                value={exportScope?.[1]?.['count1']}
                closeSearch={true}
                onChange={value => {
                  if (parseInt(value) >= parseInt(exportScope?.[1]?.['min'])) {
                    switchExportScopeCount(value, 'count1')
                  } else {
                    livecloud.tip.warn(I18NS.EXPORT_RANGE_BELOW_MIN)
                  }
                }}
              />
              -
              <LazyPlugin.Input
                value={exportScope?.[1]?.['count2']}
                closeSearch={true}
                onChange={value => {
                  if (parseInt(value) <= parseInt(exportScope?.[1]?.['max'])) {
                    switchExportScopeCount(value, 'count2')
                  } else {
                    livecloud.tip.warn(I18NS.EXPORT_RANGE_EXCEED_MAX)
                  }
                }}
              />
            </div>
          }
        </div>
        {/* 导出字段选择 */}
        <div className={`b-fx b-fx-col ${s.exportFieldsArea}`}>
          <div className={`b-fx ${s.exportFieldsChoseArea}`}>
            <div className={`lb-MuiFormLabel-root ${s.exportLabelRoot}`}>
              <div className={`lb-LBColumnLabel-content  b-fx  ${s.exportLabel}`}>
                <span>*</span>
                <span className='lb-LBLabelText-root'>{I18NS.EXPORT_FIELDS}:</span>
              </div>
            </div>
            <div className={`b-fx ${s.exportFieldsColumn}`}>
              {exportFields.map((item, index) => (
                <div key={index} >
                  <Radio
                    checked={item.check}
                    onClick={() => switchExportFields(index)}
                  />
                  {item.name}
                </div>
              ))}
            </div>
          </div>
          {
            exportFields?.[1]?.check && <div className={`b-fx ${s.exportFieldsChoseColumn}`}>
              {
                exportFields?.[1]?.children?.map((item, index) => (
                  <div key={index} >
                    <Checkbox
                      checked={item.check}
                      onClick={() => switchExportFieldsCount(index)}
                    />
                    {item.name}
                  </div>
                ))
              }
            </div>
          }
        </div>
      </div>
      {/* 确定和取消按钮*/}
      <div className={`b-fx ${s.exportFooterArea}`}>
        <ButtonBase onClick={cancel}>{I18NS.EXPORT_CANCEL}</ButtonBase>
        <ButtonBase onClick={confirm}>{I18NS.EXPORT_CONFIRM}</ButtonBase>
      </div>
    </div>
  )
}