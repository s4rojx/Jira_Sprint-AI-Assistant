import { fireEvent, render, screen } from '@testing-library/react'
import { describe, expect, it, beforeEach } from 'vitest'
import { ThemeToggle } from '../components/ThemeToggle'

describe('theme toggle', () => {
  beforeEach(() => { localStorage.clear(); document.documentElement.className = ''; document.documentElement.dataset.theme = '' })

  it('exposes an accessible toggle and switches theme', () => {
    const onToggle = () => { document.documentElement.classList.add('dark') }
    render(<ThemeToggle theme="light" onToggle={onToggle} />)
    const button = screen.getByRole('button', { name: /switch to dark theme/i })
    expect(button).toBeVisible()
    fireEvent.click(button)
    expect(document.documentElement).toHaveClass('dark')
  })
})
