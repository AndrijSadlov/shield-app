import { useMemo } from 'react'
import ReactFlow, {
  Background,
  Controls,
  MiniMap,
  MarkerType,
  Position,
  type Edge,
  type Node,
} from 'reactflow'
import type { GraphData, PermissionAction, ResourceCriticality, SubjectType } from '@/types'

const SUBJECT_STYLE: Record<SubjectType, React.CSSProperties> = {
  USER: {
    background: '#293757',
    border: '2px solid #6B9FD4',
    color: '#F5F0E8',
    borderRadius: 4,
    padding: 8,
    fontSize: 12,
    fontWeight: 600,
  },
  ROLE: {
    background: '#4D4634',
    border: '2px solid #F39200',
    color: '#F5F0E8',
    borderRadius: 4,
    padding: 8,
    fontSize: 12,
    fontWeight: 600,
  },
}

const RESOURCE_STYLE: Record<ResourceCriticality, React.CSSProperties> = {
  CRITICAL: {
    background: '#3d1a1a',
    border: '2px solid #E53935',
    color: '#F5F0E8',
    borderRadius: 4,
    padding: 8,
    fontSize: 12,
    fontWeight: 600,
  },
  HIGH: {
    background: '#3d2500',
    border: '2px solid #FF6F00',
    color: '#F5F0E8',
    borderRadius: 4,
    padding: 8,
    fontSize: 12,
    fontWeight: 600,
  },
  MEDIUM: {
    background: '#3d3000',
    border: '2px solid #F39200',
    color: '#F5F0E8',
    borderRadius: 4,
    padding: 8,
    fontSize: 12,
    fontWeight: 600,
  },
  LOW: {
    background: '#1a3020',
    border: '2px solid #4CAF50',
    color: '#F5F0E8',
    borderRadius: 4,
    padding: 8,
    fontSize: 12,
    fontWeight: 600,
  },
}

const ACTION_COLOR: Record<PermissionAction | 'inherits', string> = {
  READ: '#4CAF50',
  WRITE: '#F39200',
  EXECUTE: '#6B9FD4',
  DELETE: '#FF6F00',
  ADMIN: '#E53935',
  inherits: '#707276',
}

export function AccessGraph({ data }: { data: GraphData }) {
  const nodes = useMemo<Node[]>(() => {
    const subjectNodes = data.nodes.filter((n) => n.type === 'subject')
    const resourceNodes = data.nodes.filter((n) => n.type === 'resource')

    const result: Node[] = []
    subjectNodes.forEach((n, i) => {
      result.push({
        id: n.id,
        position: { x: 50, y: 50 + i * 90 },
        data: { label: n.label },
        style: SUBJECT_STYLE[n.subjectType ?? 'USER'],
        sourcePosition: Position.Right,
        targetPosition: Position.Left,
      })
    })
    resourceNodes.forEach((n, i) => {
      result.push({
        id: n.id,
        position: { x: 600, y: 50 + i * 90 },
        data: { label: n.label },
        style: RESOURCE_STYLE[n.criticality ?? 'MEDIUM'],
        sourcePosition: Position.Right,
        targetPosition: Position.Left,
      })
    })
    return result
  }, [data])

  const edges = useMemo<Edge[]>(
    () =>
      data.edges.map((e) => {
        const isInherits = e.label === 'inherits'
        const color =
          ACTION_COLOR[(isInherits ? 'inherits' : (e.label as PermissionAction)) ?? 'inherits']
        return {
          id: e.id,
          source: e.source,
          target: e.target,
          label: e.label,
          animated: !isInherits,
          style: {
            stroke: color,
            strokeWidth: 2,
            strokeDasharray: isInherits ? '5,5' : undefined,
          },
          labelStyle: { fill: color, fontWeight: 600, fontSize: 10 },
          labelBgStyle: { fill: '#1e1c12' },
          markerEnd: { type: MarkerType.ArrowClosed, color },
        }
      }),
    [data]
  )

  return (
    <div className="card p-0" style={{ height: '70vh' }}>
      <ReactFlow nodes={nodes} edges={edges} fitView>
        <Background color="#3d3a2a" gap={20} />
        <Controls />
        <MiniMap
          nodeColor={(n) => (n.style as any)?.background ?? '#2a2718'}
          maskColor="rgba(30, 28, 18, 0.7)"
          style={{ background: '#1e1c12' }}
        />
      </ReactFlow>
    </div>
  )
}
