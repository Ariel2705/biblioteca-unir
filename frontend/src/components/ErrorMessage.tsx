import React from 'react'

export default function ErrorMessage({ children }: { children?: React.ReactNode }) {
  if (!children) return null
  return <div style={{ color: 'red', marginTop: 6 }}>{children}</div>
}
