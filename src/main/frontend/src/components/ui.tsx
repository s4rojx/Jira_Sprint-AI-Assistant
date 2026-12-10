import type { ButtonHTMLAttributes, HTMLAttributes, InputHTMLAttributes, ReactNode, SelectHTMLAttributes } from 'react'
import { Badge as ShadcnBadge } from './ui/badge'
import { Button as ShadcnButton } from './ui/button'
import { Card as ShadcnCard, CardDescription as ShadcnCardDescription, CardHeader as ShadcnCardHeader, CardTitle as ShadcnCardTitle } from './ui/card'
import { Input as ShadcnInput } from './ui/input'
import { Progress as ShadcnProgress } from './ui/progress'

type Tone = 'neutral' | 'success' | 'warning' | 'danger' | 'info'

export function Button({ tone = 'primary', size = 'md', className = '', ...props }: ButtonHTMLAttributes<HTMLButtonElement> & { tone?: 'primary' | 'quiet' | 'danger' | 'ghost'; size?: 'sm' | 'md' }) {
  const variant = tone === 'primary' ? 'default' : tone === 'quiet' ? 'secondary' : tone === 'danger' ? 'destructive' : 'outline'
  return <ShadcnButton variant={variant} size={size === 'sm' ? 'sm' : 'default'} className={`ui-button ui-button-${tone} ui-button-${size} ${className}`} {...props} />
}

export function Card({ className = '', ...props }: HTMLAttributes<HTMLDivElement>) { return <ShadcnCard className={`ui-card ${className}`} {...props} /> }
export function CardHeader({ className = '', ...props }: HTMLAttributes<HTMLDivElement>) { return <ShadcnCardHeader className={`ui-card-header ${className}`} {...props} /> }
export function CardTitle({ className = '', children, ...props }: HTMLAttributes<HTMLDivElement> & { children: ReactNode }) { return <ShadcnCardTitle className={`ui-card-title ${className}`} {...props}>{children}</ShadcnCardTitle> }
export function CardDescription({ className = '', children, ...props }: HTMLAttributes<HTMLDivElement> & { children: ReactNode }) { return <ShadcnCardDescription className={`ui-card-description ${className}`} {...props}>{children}</ShadcnCardDescription> }
export function Badge({ tone = 'neutral', children }: { tone?: Tone; children: ReactNode }) { const variant = tone === 'danger' ? 'destructive' : tone === 'success' ? 'secondary' : tone === 'info' ? 'outline' : 'ghost'; return <ShadcnBadge variant={variant} className={`ui-badge ui-badge-${tone}`}>{children}</ShadcnBadge> }
export function Progress({ value, tone = 'blue' }: { value: number; tone?: 'blue' | 'green' | 'amber' | 'red' }) { return <ShadcnProgress value={Math.max(0, Math.min(100, value))} className={`ui-progress ui-progress-${tone}`} aria-label={`${Math.round(value)} percent complete`} /> }
export function Input(props: InputHTMLAttributes<HTMLInputElement>) { return <ShadcnInput className="ui-input" {...props} /> }
export function Select(props: SelectHTMLAttributes<HTMLSelectElement>) { return <select className="ui-select" {...props} /> }
export function Divider() { return <div className="ui-divider" /> }
export function EmptyState({ icon, title, description, action }: { icon: ReactNode; title: string; description: string; action?: ReactNode }) { return <div className="empty-state"><div className="empty-state-icon">{icon}</div><h3>{title}</h3><p>{description}</p>{action}</div> }
