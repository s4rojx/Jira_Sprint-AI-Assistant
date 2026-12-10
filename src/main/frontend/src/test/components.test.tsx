import { fireEvent, render, screen } from '@testing-library/react'
import { describe, expect, it } from 'vitest'
import { RiskList } from '../components/RiskList'
import { SprintAnalysis } from '../pages/SprintAnalysis'
import { risk, workspace } from './fixtures'

describe('Sprintmate decision components', () => {
  it('expands a risk and exposes its factors and mitigation', () => {
    render(<RiskList risks={[risk]} />)
    expect(screen.queryByText('Assign an owner')).not.toBeInTheDocument()
    fireEvent.click(screen.getByRole('button', { name: /SPM-2/i }))
    expect(screen.getByText('Unassigned')).toBeInTheDocument()
    expect(screen.getByText('Assign an owner')).toBeInTheDocument()
  })

  it('filters issues and opens the issue detail drawer', () => {
    render(<SprintAnalysis workspace={workspace} />)
    expect(screen.getByText('Create sprint telemetry')).toBeInTheDocument()
    fireEvent.change(screen.getByRole('textbox', { name: 'Search issues' }), { target: { value: 'retry' } })
    expect(screen.queryByText('Create sprint telemetry')).not.toBeInTheDocument()
    expect(screen.getByText('Resolve Jira retry behaviour')).toBeInTheDocument()
    fireEvent.click(screen.getByText('Resolve Jira retry behaviour'))
    expect(screen.getByRole('button', { name: 'Close issue details' })).toBeInTheDocument()
    expect(screen.getByText('Assignee')).toBeInTheDocument()
  })
})
