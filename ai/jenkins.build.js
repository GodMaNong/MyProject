const path = require('path')
const { promises: fs } = require('fs')
const _fs = require('fs')
const cp = require('child_process')

const VERSION = '1.0.0'

function smash(files) {
  return new Promise((resolve, reject) => {
    let deleteCount = files.length
    if (deleteCount === 0) {
      resolve(undefined)
    }
    else {
      files.forEach(file => {
        _smash(file, function (err) {
          if (err) {
            reject(err)
          }
          else {
            --deleteCount === 0 && resolve(undefined)
          }
        }, { isNodeModule: false })
      })
    }
  })
}
function _smash(file, cb, options) {
  _fs.lstat(file, (err, stat) => {
    if (err) {
      cb(err)
    }
    else {
      if (stat.isDirectory()) {
        if (options.isNodeModule) {
          rmdirS(file, cb, options)
        }
        else {
          rmdir(file, cb, options)
        }
      }
      else {
        _fs.unlink(file, (err) => {
          cb(err)
        })
      }
    }
  })
}
function rmdir(folder, cb, options) {
  _fs.rmdir(folder, err => {
    if (err && (err.code === 'ENOTEMPTY' || err.code === 'EEXIST' || err.code === 'EPERM')) {
      rmdirS(folder, cb, options)
    }
    else {
      cb(err)
    }
  })
}
function rmdirS(folder, cb, options) {
  _fs.readdir(folder, (er, files) => {
    let n = files.length
    if (n === 0)
      return _fs.rmdir(folder, cb)
    files.forEach(f => {
      _smash(path.join(folder, f), err => {
        if (er) {
          cb(err)
        }
        else {
          if (--n === 0) {
            rmdir(folder, cb, options)
          }
        }
      }, options)
    })
  })
}


/** 更新前端模块版本号 */
class UpdateVersion {

  constructor(version) {
    this.version = version
  }

  async render() {

    const allFrontEnd = await Tools.findFrontend()

    // 获取所有前端模块的package.json
    const allFrontEndPackage = allFrontEnd.map(projectName => path.join(__dirname, projectName, 'package.json'))
    // 获取所有的plugin.json
    const allFrontEndPluginJson = allFrontEnd.map(projectName => path.join(__dirname, projectName, 'src', 'plugin.json'))

    // 写入版本
    for (let index in allFrontEnd) {
      // 修改package.json的version
      await this.updateVersion(allFrontEndPackage[index])
      // 修改plugin.json的version
      await this.updateVersion(allFrontEndPluginJson[index])
      console.log(`已把 ${allFrontEnd[index]} 版本修改为 ${this.version}`)
    }

  }

  async updateVersion(projectPath) {
    const content = JSON.parse((await fs.readFile(projectPath)).toString())
    content['version'] = this.version
    await fs.writeFile(projectPath, JSON.stringify(content, null, 2))
  }

}

class Tools {

  static isWin = process.platform === 'win32'

  /** 寻找所有的前端工程 */
  static async findFrontend() {
    return (await fs.readdir(__dirname) || []).filter(t => /^Frontend/.test(t) && !/\.zip$/.test(t))
  }

  static #escapeArg(arg, quote) {
    arg = '' + arg
    if (!quote) {
      arg = arg.replace(/([\(\)%!\^<>&|;,"' ])/g, '^$1')
    } else {
      arg = arg.replace(/(\\*)"/gi, '$1$1\\"')
      arg = arg.replace(/(\\*)$/, '$1$1')
      arg = '"' + arg + '"'
    }
    return arg
  }

  static #getParams(command, args = [], options = {}) {
    if (Tools.isWin) {
      // window需要特殊处理
      // 把 command 中的 ( ) % ! ^ < > & | ; , 字符前面加上 ^  
      command = command.replace(/([\(\)%!\^<>&|;, ])/g, '^$1')
      args = (args || []).map(function (arg) {
        return Tools.#escapeArg(arg, command !== 'echo')
      })
      args = ['/s', '/c', '"' + command + (args.length ? ' ' + args.join(' ') : '') + '"']
      command = 'cmd'
      options = options || {}
      options.windowsVerbatimArguments = true
    }
    return { command, args, options }
  }

  /** 执行命令 */
  static exec(_command, _args, _options) {

    return new Promise((resolve, reject) => {
      let { command, args, options } = Tools.#getParams(_command, _args, _options)
      const childProcess = cp.spawn(command, args, options)
      const buffer = []
      childProcess.stdout && childProcess.stdout.on('data', buffer.push.bind(buffer))
      childProcess.addListener('error', reject)
      childProcess.addListener('exit', () => {
        resolve(Buffer.concat(buffer))
      })

    })

  }

  /** 创建Tomcat文件夹 */
  static async createTomcatFolder(baseFolder) {
    let currentPath = baseFolder
    const paths = ['tomcat', 'LiveBOS', 'LiveBOSCore']
    for (let layer of paths) {
      currentPath = path.join(currentPath, layer)
      await fs.mkdir(currentPath)
    }
  }

}

class BuildFlow {

  // 存储可用的前端项目，（src文件存在>1个）
  completeProject = []
  // 当前任务
  currentTask = 1
  // 所有任务
  taskSize = 0

  render() {
    this.firstFlow()
  }

  // 1. 寻找可用的前端工程
  async firstFlow() {
    console.log('- firstFlow: 寻找可用的前端工程')
    // 获取所有前端项目
    const allProject = await Tools.findFrontend()
    // 获取所有可用的项目
    for (let project of allProject) {
      if ((await fs.readdir(path.join(__dirname, project, 'src'))).length > 1) {
        this.completeProject.push(project)
        // 移除之前的打包路径
        await Tools.exec('rm', ['-rf', 'build'], { cwd: path.join(__dirname, project) })
      }
    }
    const buildProjects = new Set(process.argv.slice(2))
    const matchArr = this.completeProject.filter(t => buildProjects.has(t))
    // 只要有匹配上的，那就是有筛选条件
    if (matchArr.length) {
      this.completeProject = matchArr
    }
    this.taskSize = this.completeProject.length
    if (Tools.isWin) {
      this.threeFlow()
    } else {
      this.secondFlow()
    }
  }

  // 2. 安装依赖
  async secondFlow() {
    console.log('- secondFlow: 安装依赖')
    for (let project of this.completeProject) {
      console.log(`正在安装${project}依赖（${this.currentTask++}/${this.taskSize}）`)
      await Tools.exec('npm', ['i'], { cwd: path.join(__dirname, project) })
    }
    this.currentTask = 1
    this.threeFlow()
  }

  // 3. 打包
  async threeFlow() {
    console.log('- threeFlow: 打包')
    for (let project of this.completeProject) {
      // 移除打包目录下的build文件夹
      try {
        await smash([path.join(__dirname, project, 'build')])
      } catch (e) { }
      console.log(`正在打包${project}（${this.currentTask++}/${this.taskSize}）`)
      await Tools.exec('npm', ['run', 'build'], { cwd: path.join(__dirname, project) })
    }
    this.currentTask = 1
    this.fourFlow()
  }

  // 4. 创建 tomcat/LiveBOS/LiveBOSCore/ 文件夹
  //    把 build/plugins 文件夹移动到 tomcat/LiveBOS/LiveBOSCore/ 下
  async fourFlow() {
    console.log('- fourFlow: 创建完整补丁路径')
    for (let project of this.completeProject) {
      console.log(`正在为${project}创建完整路径（${this.currentTask++}/${this.taskSize}）`)
      const buildPath = path.join(__dirname, project, 'build')
      await Tools.createTomcatFolder(buildPath)
      await fs.rename(path.join(buildPath, 'plugins'), path.join(buildPath, `tomcat/LiveBOS/LiveBOSCore/plugins`))
    }
    this.currentTask = 1
    this.fiveFlow()
  }

  // 5. 压缩成zip文件
  async fiveFlow() {
    console.log('- fiveFlow: 压缩')
    for (let project of this.completeProject) {
      console.log(`正在打包${project}（${this.currentTask++}/${this.taskSize}）`)
      if (Tools.isWin) {
        await Tools.exec('7z', ['a', `${project}.zip`, 'tomcat'], { cwd: path.join(__dirname, project, 'build') })
      } else {
        await Tools.exec('zip', ['-r', `${project}.zip`, 'tomcat'], { cwd: path.join(__dirname, project, 'build') })
      }
    }
    this.currentTask = 1
    this.sixFlow()
  }

  // 6. 把所有的zip全部移动到项目根目录下
  async sixFlow() {
    console.log('- sixFlow: 移动压缩包')
    // 验证打包路径是否存在
    const buildPath = path.join(__dirname, 'build')
    try {
      await fs.stat(buildPath)
      await smash([buildPath])
    } catch (e) {}
    // 移除build文件夹
    try {
      // 创建一个文件夹存放zip
      await fs.mkdir(path.join(__dirname, 'build'))
      for (let project of this.completeProject) {
        console.log(`正在移动${project}（${this.currentTask++}/${this.taskSize}）`)
        const zipName = `${project}.zip`
        await fs.rename(
          path.join(__dirname, project, 'build', zipName),
          path.join(__dirname, 'build', zipName)
        )
      }
    } catch (e) {
      console.error(e)
    }
    this.sevenFlow()
  }

  // 7. 完成
  async sevenFlow() {
    console.log('完成')
  }

}

const behavior = process.argv.slice(2)

// 只要behavior有值，那就是打包
if (behavior.length) {
  new BuildFlow().render()
}
// 没值就是更新版本号
else {
  new UpdateVersion(VERSION).render()
}