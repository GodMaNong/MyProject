// @ts-nocheck
const { loading, tip, basename, REQUEST_ERROR, axios } = livecloud

export function request<T>(url: string, sendData?: any, showLoading: boolean = true) {
  showLoading && loading.show()
  const config: any = {
    headers: {
      'x-pt': 'json',
    }
  }
  return new Promise<T>(async (resolve, reject) => {
    const res = await axios.post<IResponse<T>>(
      `${basename}${url}`,
      sendData,
      config
    )
    const { data } = res
    if (data.success) {
      resolve(data as T)
    } else {
      // @ts-ignore
      reject(data.msg ?? data.message)
    }
  })
    .catch(e => {
      tip.error(e)
      return REQUEST_ERROR
    })
    .finally(() => {
      showLoading && loading.close()
    }) as Promise<T | typeof REQUEST_ERROR>
}