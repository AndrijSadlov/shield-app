import { api } from './axios'

export const reportApi = {
  download: async (systemId: number, assessmentId: number) => {
    const response = await api.get(`/systems/${systemId}/report/${assessmentId}`, {
      responseType: 'blob',
    })
    const blob = new Blob([response.data], { type: 'application/pdf' })
    const url = window.URL.createObjectURL(blob)
    const a = document.createElement('a')
    a.href = url
    a.download = `shield-report-${assessmentId}.pdf`
    document.body.appendChild(a)
    a.click()
    a.remove()
    window.URL.revokeObjectURL(url)
  },
}
