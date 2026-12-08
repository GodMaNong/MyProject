// @ts-nocheck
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
// FormData格式
export function creatorFormRequest<T>(url: string, sendData?: any) {
  loading.show()
  return new Promise<T>(async (resolve, reject) => {
    const res = await axios.post<IResponse<T>>(
      `${basename}${url}`,
      sendData,
      {
        headers: {
          'Accept': 'text/event-stream'
        }
      }
    )
    if (res?.status === 200) {
      resolve(res.data as any)
    } else {
      reject(res?.statusText)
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
// stream格式
interface IResponse<T> {
  success: boolean;
  data: T;
  msg: string;
}
