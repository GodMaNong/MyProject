const { loading, tip, basename, REQUEST_ERROR, axios } = livecloud

export function request<T>(url: string, sendData?: any) {
  loading.show()
  return new Promise<T>(async (resolve, reject) => {
    const { data: { success, data, msg } } = await axios.post<IResponse<T>>(
      `${basename}${url}`,
      sendData
    )
    if (success) {
      resolve(data as T)
    } else {
      reject(msg)
    }
  })
    .catch(e => {
      tip.error(e)
      return REQUEST_ERROR
    })
    .finally(() => {
      loading.close()
    }) as Promise<T | typeof REQUEST_ERROR>
}