import { useEffect, useState } from 'react'
import { useNavigate, useParams } from 'react-router-dom'
import { Download, FileText, ArrowLeft } from 'lucide-react'
import { reportApi } from '@/api/report.api'
import { useAssessment } from '@/hooks/useAssessment'
import { ResilienceBadge } from '@/components/common/ResilienceBadge'

export function ReportPage() {
  const { id, aid } = useParams<{ id: string; aid: string }>()
  const systemId = Number(id)
  const assessmentId = Number(aid)
  const { data: assessment, isLoading } = useAssessment(systemId, assessmentId)
  const [downloading, setDownloading] = useState(false)
  const nav = useNavigate()

  const onDownload = async () => {
    setDownloading(true)
    try {
      await reportApi.download(systemId, assessmentId)
    } finally {
      setDownloading(false)
    }
  }

  useEffect(() => {
    if (assessment && !downloading) {
      onDownload()
    }
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [assessment])

  return (
    <div className="space-y-6">
      <header className="flex items-center justify-between">
        <div>
          <h1 className="text-3xl font-extrabold text-gold mb-1">PDF Звіт</h1>
          <p className="text-text-muted">Згенерований звіт оцінювання</p>
        </div>
        <button onClick={() => nav(-1)} className="btn-secondary">
          <ArrowLeft className="w-4 h-4" /> Назад
        </button>
      </header>

      {isLoading ? (
        <div className="card text-text-muted">Завантаження…</div>
      ) : assessment ? (
        <div className="card text-center py-16">
          <FileText className="w-16 h-16 text-gold mx-auto mb-4" />
          <h3 className="text-xl font-bold text-text-primary mb-2">{assessment.systemName}</h3>
          <div className="flex items-center justify-center gap-3 mb-4">
            <span className="text-3xl font-extrabold text-gold">
              {assessment.overallScore.toFixed(1)}
            </span>
            <ResilienceBadge level={assessment.resilienceLevel} />
          </div>
          <p className="text-text-muted mb-6">
            Звіт містить детальний аналіз 6 метрик стійкості та рекомендації
          </p>
          <button onClick={onDownload} className="btn-primary" disabled={downloading}>
            <Download className="w-4 h-4" />
            {downloading ? 'Генерую…' : 'Завантажити PDF'}
          </button>
        </div>
      ) : (
        <div className="card text-text-muted">Звіт не знайдено</div>
      )}
    </div>
  )
}
