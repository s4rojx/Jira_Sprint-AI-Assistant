import type { ReactNode, CSSProperties } from 'react'

export type ChartConfig = Record<string, { label: string; color: string }>
export function ChartContainer({ config, children, className = '' }: { config: ChartConfig; children: ReactNode; className?: string }) { return <div className={`chart-container ${className}`} style={Object.fromEntries(Object.entries(config).map(([key, value]) => [`--chart-${key}`, value.color])) as CSSProperties}>{children}</div> }
export function ChartLegend({ config }: { config: ChartConfig }) { return <div className="chart-legend">{Object.entries(config).map(([key, value]) => <span key={key}><i style={{ background: value.color }} />{value.label}</span>)}</div> }
