/**
 * 本地音频存储工具
 * 使用 IndexedDB 存储用户选择的本地音频文件
 * 实现跨页面刷新的音频持久化
 */

const DB_NAME = 'pleps_audio_db'
const DB_VERSION = 1
const STORE_NAME = 'local_audio'
const AUDIO_KEY = 'user_local_audio'

// localStorage 键名（存储文件名）
const FILENAME_KEY = 'local_audio_filename'

let dbInstance = null

/**
 * 打开/创建 IndexedDB 数据库
 */
function openDB() {
  return new Promise((resolve, reject) => {
    if (dbInstance) {
      resolve(dbInstance)
      return
    }

    const request = indexedDB.open(DB_NAME, DB_VERSION)

    request.onerror = () => {
      console.error('IndexedDB 打开失败:', request.error)
      reject(request.error)
    }

    request.onsuccess = () => {
      dbInstance = request.result
      resolve(dbInstance)
    }

    request.onupgradeneeded = (event) => {
      const db = event.target.result
      if (!db.objectStoreNames.contains(STORE_NAME)) {
        db.createObjectStore(STORE_NAME)
      }
    }
  })
}

/**
 * 保存音频文件到 IndexedDB
 * @param {File} file - 音频文件对象
 * @returns {Promise<void>}
 */
export async function saveAudioFile(file) {
  try {
    // 先读取文件（在事务外部完成）
    const arrayBuffer = await readFileAsArrayBuffer(file)
    
    const db = await openDB()
    
    return new Promise((resolve, reject) => {
      const transaction = db.transaction([STORE_NAME], 'readwrite')
      const store = transaction.objectStore(STORE_NAME)
      
      const audioData = {
        data: arrayBuffer,
        name: file.name,
        type: file.type,
        size: file.size,
        savedAt: Date.now()
      }
      
      const request = store.put(audioData, AUDIO_KEY)
      
      request.onsuccess = () => {
        // 同时保存文件名到 localStorage（用于快速显示）
        localStorage.setItem(FILENAME_KEY, file.name)
        resolve()
      }
      
      request.onerror = () => {
        reject(request.error)
      }
    })
  } catch (e) {
    console.error('保存音频文件失败:', e)
    throw e
  }
}

/**
 * 将文件读取为 ArrayBuffer
 * @param {File} file
 * @returns {Promise<ArrayBuffer>}
 */
function readFileAsArrayBuffer(file) {
  return new Promise((resolve, reject) => {
    const reader = new FileReader()
    reader.onload = () => resolve(reader.result)
    reader.onerror = () => reject(reader.error)
    reader.readAsArrayBuffer(file)
  })
}

/**
 * 从 IndexedDB 加载音频文件
 * @returns {Promise<{url: string, name: string} | null>}
 */
export async function loadAudioFile() {
  try {
    const db = await openDB()
    
    return new Promise((resolve, reject) => {
      const transaction = db.transaction([STORE_NAME], 'readonly')
      const store = transaction.objectStore(STORE_NAME)
      const request = store.get(AUDIO_KEY)
      
      request.onsuccess = () => {
        const audioData = request.result
        if (!audioData) {
          resolve(null)
          return
        }
        
        // 从 ArrayBuffer 创建 Blob 和 URL
        const blob = new Blob([audioData.data], { type: audioData.type })
        const url = URL.createObjectURL(blob)
        
        resolve({
          url,
          name: audioData.name,
          size: audioData.size,
          savedAt: audioData.savedAt
        })
      }
      
      request.onerror = () => {
        reject(request.error)
      }
    })
  } catch (e) {
    console.error('加载音频文件失败:', e)
    return null
  }
}

/**
 * 删除存储的音频文件
 * @returns {Promise<void>}
 */
export async function deleteAudioFile() {
  try {
    const db = await openDB()
    
    return new Promise((resolve, reject) => {
      const transaction = db.transaction([STORE_NAME], 'readwrite')
      const store = transaction.objectStore(STORE_NAME)
      const request = store.delete(AUDIO_KEY)
      
      request.onsuccess = () => {
        localStorage.removeItem(FILENAME_KEY)
        resolve()
      }
      
      request.onerror = () => {
        reject(request.error)
      }
    })
  } catch (e) {
    console.error('删除音频文件失败:', e)
    throw e
  }
}

/**
 * 获取存储的文件名（快速访问，不需要打开 IndexedDB）
 * @returns {string | null}
 */
export function getStoredFilename() {
  return localStorage.getItem(FILENAME_KEY)
}

/**
 * 检查是否有存储的音频文件
 * @returns {boolean}
 */
export function hasStoredAudio() {
  return !!localStorage.getItem(FILENAME_KEY)
}
