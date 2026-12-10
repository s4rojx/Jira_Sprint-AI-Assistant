import axios from 'axios'
import { describe, expect, it } from 'vitest'
import { getApiError } from '../api/client'

describe('API recovery messaging', () => {
  it('explains network failures', () => {
    expect(getApiError({ code: 'ERR_NETWORK', isAxiosError: true })).toContain('cannot reach the backend')
  })

  it('explains Jira gateway failures', () => {
    const error = new axios.AxiosError('bad gateway', 'ERR_BAD_RESPONSE', undefined, undefined, { status: 502, data: {} } as never)
    expect(getApiError(error)).toContain('Jira could not provide sprint data')
  })

  it('preserves structured server messages', () => {
    const error = new axios.AxiosError('bad request', 'ERR_BAD_REQUEST', undefined, undefined, { status: 400, data: { message: 'Board is unavailable' } } as never)
    expect(getApiError(error)).toBe('Board is unavailable')
  })
})
