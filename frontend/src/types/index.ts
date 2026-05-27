export type AccessModelType = 'DAC' | 'MAC' | 'RBAC' | 'ABAC'
export type SubjectType = 'USER' | 'ROLE'
export type PermissionAction = 'READ' | 'WRITE' | 'EXECUTE' | 'DELETE' | 'ADMIN'
export type ResourceCriticality = 'LOW' | 'MEDIUM' | 'HIGH' | 'CRITICAL'
export type ResilienceLevel = 'HIGH' | 'MEDIUM' | 'LOW'

export interface AccessSystem {
  id: number
  name: string
  description: string
  modelType: AccessModelType
  createdAt: string
  updatedAt: string
  subjectsCount: number
  resourcesCount: number
  lastScore?: number | null
  lastResilienceLevel?: ResilienceLevel | null
}

export interface Subject {
  id: number
  name: string
  type: SubjectType
  description: string
  parentRoleId?: number | null
  parentRoleName?: string | null
}

export interface Resource {
  id: number
  name: string
  description: string
  criticality: ResourceCriticality
}

export interface Permission {
  id: number
  subjectId: number
  subjectName: string
  resourceId: number
  resourceName: string
  action: PermissionAction
  granted: boolean
}

export interface MatrixCell {
  subjectId: number
  resourceId: number
  action: PermissionAction
  granted: boolean
  permissionId: number | null
}

export interface PermissionMatrix {
  subjects: Subject[]
  resources: Resource[]
  cells: MatrixCell[]
}

export interface SodConflict {
  id: number
  actionA: PermissionAction
  resourceAId: number
  resourceAName: string
  actionB: PermissionAction
  resourceBId: number
  resourceBName: string
  description: string
}

export interface AssessmentItem {
  metricCode: string
  metricName: string
  rawValue: number
  weight: number
  score: number
  details: string
}

export interface Assessment {
  id: number
  systemId: number
  systemName: string
  overallScore: number
  resilienceLevel: ResilienceLevel
  createdAt: string
  createdByName?: string | null
  items: AssessmentItem[]
}

export interface GraphNode {
  id: string
  label: string
  type: 'subject' | 'resource'
  subjectType?: SubjectType
  criticality?: ResourceCriticality
}

export interface GraphEdge {
  id: string
  source: string
  target: string
  label: string
}

export interface GraphData {
  nodes: GraphNode[]
  edges: GraphEdge[]
}

export interface LoginResponse {
  token: string
  userId: number
  username: string
  fullName: string
}
