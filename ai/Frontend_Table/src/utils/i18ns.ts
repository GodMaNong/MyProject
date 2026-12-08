/** 国际化 */
export const I18NS = new Proxy({
  i18ns:                             {},
  /** 助理名称 */
  // ASSISTANT_NAME:                    'livecloud.ai.page.assistant.name',
 
},
{
  get: (target, key) => target.i18ns[target[key]]
}
)