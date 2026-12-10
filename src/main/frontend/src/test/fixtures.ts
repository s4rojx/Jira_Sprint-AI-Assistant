import type { Issue, RiskItem, SprintWorkspace } from '../types/sprint'

export const issue = (overrides: Partial<Issue> = {}): Issue => ({
  key: 'SPM-1', id: '1', summary: 'Create sprint telemetry', issueType: 'Story', status: 'In Progress',
  statusCategory: 'In Progress', priority: 'High', assignee: 'Ricky Ghosh', reporter: 'Product Owner',
  storyPoints: 5, labels: ['telemetry'], originalEstimate: 8, remainingEstimate: 4, timeSpent: 4,
  created: '2026-12-01T10:00:00Z', updated: '2026-12-09T10:00:00Z', resolutionDate: null,
  sprintId: '1', sprintName: 'Sprint 1', ...overrides,
})

export const risk: RiskItem = {
  issueKey: 'SPM-2', summary: 'Resolve Jira retry behaviour', assignee: null, riskScore: .82,
  riskLevel: 'HIGH', factors: ['Unassigned'], mitigations: ['Assign an owner'],
}

export const workspace: SprintWorkspace = {
  sprint: { id: '1', name: 'Sprint 1', state: 'active', goal: 'Ship a reliable demo', startDate: '2026-12-01', endDate: '2026-12-20', completeDate: null, totalIssues: 2, completedIssues: 1, inProgressIssues: 1, blockedIssues: 0, issues: [issue(), issue({ key: 'SPM-2', id: '2', summary: 'Resolve Jira retry behaviour', status: 'To Do', statusCategory: 'To Do', priority: 'Medium', assignee: null, storyPoints: 3 })] },
  analysis: { sprintId: '1', sprintName: 'Sprint 1', state: 'active', totalIssues: 2, completedIssues: 1, inProgressIssues: 1, blockedIssues: 0, unassignedActiveIssues: 1, totalStoryPoints: 8, completedStoryPoints: 5, completionRate: 62.5, workloadByAssignee: { 'Ricky Ghosh': 1, Unassigned: 1 }, identifiedRisks: ['Unassigned work'] },
  health: { sprintId: '1', status: 'WATCH', statusReason: 'One active issue is unassigned', completionRate: 62.5, totalIssues: 2, completedIssues: 1, blockedIssues: 0, recommendations: ['Assign SPM-2'] },
  prediction: { sprintId: '1', completionProbability: .72, daysRemaining: 8, trend: 'ON_TRACK', insights: [], bottlenecks: [], suggestedActions: ['Assign SPM-2'], signals: { paceRatio: .8, elapsedFraction: .45, blockedPenalty: 0, unassignedPenalty: .1, model: 'deterministic-v1', explanation: 'Based on pace and ownership.' } },
  risks: [risk], recommendations: [],
}
