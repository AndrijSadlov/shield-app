import { useParams } from 'react-router-dom'
import { SodMatrix } from '@/components/matrix/SodMatrix'

export function SodMatrixPage() {
  const { id } = useParams<{ id: string }>()
  return (
    <div className="space-y-6">
      <header>
        <h1 className="text-3xl font-extrabold text-gold mb-1">Матриця конфліктів SoD</h1>
        <p className="text-text-muted">
          Несумісні пари прав, наявність обох з яких в одного суб'єкта порушує принцип розподілу обов'язків
        </p>
      </header>
      <SodMatrix systemId={Number(id)} />
    </div>
  )
}
