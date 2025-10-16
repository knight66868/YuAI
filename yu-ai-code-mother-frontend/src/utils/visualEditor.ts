/**
 * 可视化编辑工具
 * 用于在iframe中实现元素选择和编辑功能
 */

export interface SelectedElement {
  tagName: string
  className: string
  id: string
  textContent: string
  xpath: string
  outerHTML: string
}

export class VisualEditor {
  private iframe: HTMLIFrameElement | null = null
  private isEditMode = false
  private injectedScript: HTMLScriptElement | null = null
  private onElementSelected: ((element: SelectedElement) => void) | null = null

  constructor() {}

  /**
   * 初始化可视化编辑器
   * @param iframe iframe元素
   * @param onElementSelected 元素选中回调
   */
  init(iframe: HTMLIFrameElement, onElementSelected: (element: SelectedElement) => void) {
    this.iframe = iframe
    this.onElementSelected = onElementSelected

    // 监听iframe加载完成
    iframe.addEventListener('load', () => {
      if (this.isEditMode) {
        this.injectEditorScript()
      }
    })

    // 监听来自iframe的消息
    window.addEventListener('message', this.handleMessage.bind(this))
  }

  /**
   * 处理来自iframe的消息
   */
  private handleMessage(event: MessageEvent) {
    // 确保消息来自同域的iframe
    if (!this.iframe || !event.data) return

    const { type, data } = event.data

    if (type === 'ELEMENT_SELECTED' && this.onElementSelected) {
      this.onElementSelected(data)
    }
  }

  /**
   * 开启编辑模式
   */
  enableEditMode() {
    console.log('可视化编辑器：尝试开启编辑模式')
    this.isEditMode = true
    this.injectEditorScript()
  }

  /**
   * 检查iframe是否可访问（同源检查）
   */
  checkIframeAccess(): boolean {
    if (!this.iframe) return false
    
    try {
      const iframeDoc = this.iframe.contentDocument || this.iframe.contentWindow?.document
      if (!iframeDoc) {
        console.error('可视化编辑器：无法访问iframe文档，可能是跨域问题')
        return false
      }
      return true
    } catch (error) {
      console.error('可视化编辑器：跨域错误，无法访问iframe内容', error)
      return false
    }
  }

  /**
   * 关闭编辑模式
   */
  disableEditMode() {
    this.isEditMode = false
    this.removeEditorScript()
  }

  /**
   * 向iframe注入编辑器脚本
   */
  private injectEditorScript() {
    if (!this.iframe) {
      console.warn('可视化编辑器：iframe 不存在')
      return
    }

    try {
      const iframeDoc = this.iframe.contentDocument || this.iframe.contentWindow?.document
      if (!iframeDoc) {
        console.warn('可视化编辑器：无法访问 iframe 文档')
        return
      }

      if (!iframeDoc.body) {
        console.warn('可视化编辑器：iframe body 不存在')
        return
      }

      // 如果已经注入过，先移除
      this.removeEditorScript()

      console.log('可视化编辑器：开始注入脚本...')

      // 创建并注入样式
      const style = iframeDoc.createElement('style')
      style.id = 'visual-editor-style'
      style.textContent = `
        .ve-hover-border {
          outline: 2px dashed #1890ff !important;
          outline-offset: 2px !important;
          cursor: pointer !important;
        }
        .ve-selected-border {
          outline: 3px solid #ff4d4f !important;
          outline-offset: 2px !important;
          cursor: pointer !important;
          background-color: rgba(255, 77, 79, 0.05) !important;
        }
      `
      iframeDoc.head.appendChild(style)

      // 创建并注入脚本
      const script = iframeDoc.createElement('script')
      script.id = 'visual-editor-script'
      script.textContent = `
        (function() {
          let hoveredElement = null;
          let selectedElement = null;

          // 获取元素的XPath
          function getXPath(element) {
            if (element.id) {
              return '//*[@id="' + element.id + '"]';
            }
            if (element === document.body) {
              return '/html/body';
            }
            
            let ix = 0;
            const siblings = element.parentNode ? element.parentNode.childNodes : [];
            for (let i = 0; i < siblings.length; i++) {
              const sibling = siblings[i];
              if (sibling === element) {
                const parentPath = element.parentNode ? getXPath(element.parentNode) : '';
                return parentPath + '/' + element.tagName.toLowerCase() + '[' + (ix + 1) + ']';
              }
              if (sibling.nodeType === 1 && sibling.tagName === element.tagName) {
                ix++;
              }
            }
            return '';
          }

          // 鼠标移入事件
          function handleMouseOver(e) {
            e.stopPropagation();
            
            // 移除之前的悬浮样式
            if (hoveredElement && hoveredElement !== selectedElement) {
              hoveredElement.classList.remove('ve-hover-border');
            }
            
            hoveredElement = e.target;
            
            // 添加悬浮样式（除非已经是选中状态）
            if (hoveredElement !== selectedElement) {
              hoveredElement.classList.add('ve-hover-border');
            }
          }

          // 鼠标移出事件
          function handleMouseOut(e) {
            e.stopPropagation();
            if (hoveredElement && hoveredElement !== selectedElement) {
              hoveredElement.classList.remove('ve-hover-border');
            }
          }

          // 点击事件
          function handleClick(e) {
            e.preventDefault();
            e.stopPropagation();
            
            // 移除之前选中元素的样式
            if (selectedElement) {
              selectedElement.classList.remove('ve-selected-border');
              selectedElement.classList.remove('ve-hover-border');
            }
            
            // 设置新的选中元素
            selectedElement = e.target;
            selectedElement.classList.remove('ve-hover-border');
            selectedElement.classList.add('ve-selected-border');
            
            // 获取元素信息
            const elementInfo = {
              tagName: selectedElement.tagName,
              className: selectedElement.className.replace(/ve-[a-z-]+/g, '').trim(),
              id: selectedElement.id || '',
              textContent: selectedElement.textContent.trim().substring(0, 200),
              xpath: getXPath(selectedElement),
              outerHTML: selectedElement.outerHTML.substring(0, 500)
            };
            
            // 发送消息给父窗口
            window.parent.postMessage({
              type: 'ELEMENT_SELECTED',
              data: elementInfo
            }, '*');
          }

          // 添加事件监听
          document.body.addEventListener('mouseover', handleMouseOver, true);
          document.body.addEventListener('mouseout', handleMouseOut, true);
          document.body.addEventListener('click', handleClick, true);

          console.log('可视化编辑器：事件监听已添加');

          // 保存清理函数
          window.__visualEditorCleanup = function() {
            document.body.removeEventListener('mouseover', handleMouseOver, true);
            document.body.removeEventListener('mouseout', handleMouseOut, true);
            document.body.removeEventListener('click', handleClick, true);
            
            // 移除所有样式
            document.querySelectorAll('.ve-hover-border, .ve-selected-border').forEach(el => {
              el.classList.remove('ve-hover-border', 've-selected-border');
            });
          };
        })();
      `
      iframeDoc.body.appendChild(script)
      this.injectedScript = script
      console.log('可视化编辑器：脚本注入成功！')
    } catch (error) {
      console.error('可视化编辑器：注入脚本失败', error)
    }
  }

  /**
   * 移除编辑器脚本
   */
  private removeEditorScript() {
    if (!this.iframe) return

    try {
      const iframeDoc = this.iframe.contentDocument || this.iframe.contentWindow?.document
      if (!iframeDoc) return

      // 调用清理函数
      const iframeWindow = this.iframe.contentWindow as any
      if (iframeWindow?.__visualEditorCleanup) {
        iframeWindow.__visualEditorCleanup()
      }

      // 移除注入的脚本和样式
      const script = iframeDoc.getElementById('visual-editor-script')
      const style = iframeDoc.getElementById('visual-editor-style')
      
      if (script) script.remove()
      if (style) style.remove()
      
      this.injectedScript = null
    } catch (error) {
      console.error('移除编辑器脚本失败:', error)
    }
  }

  /**
   * 清理资源
   */
  destroy() {
    this.disableEditMode()
    window.removeEventListener('message', this.handleMessage.bind(this))
    this.iframe = null
    this.onElementSelected = null
  }
}

