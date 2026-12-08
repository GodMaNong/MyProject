interface IProcess {
  env: {
    NODE_ENV: 'development' | 'production'
  }
}

declare module '@livebos/grid-ui'
declare module '@livebos/grid-core'

// @ts-ignore
declare const process: IProcess
