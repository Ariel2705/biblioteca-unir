import React, { useEffect, useState } from 'react'
import { listLoans, returnLoan } from '../services/loanService'
import { Link as RouterLink } from 'react-router-dom'
import { Container, Box, Typography, Table, TableHead, TableRow, TableCell, TableBody, Button } from '@mui/material'

export default function History(){
  const [loans, setLoans] = useState<any[]>([])

  useEffect(()=>{ load() }, [])

  function load(){ listLoans().then(r=>setLoans(r.data.content || r.data)) }

  function onReturn(id:number){ returnLoan(id).then(()=>load()) }

  return (
    <Container>
      <Box sx={{ mt: 4, mb: 2, display: 'flex', justifyContent: 'space-between', alignItems: 'center' }}>
        <Typography variant="h5">Loans</Typography>
        <Button component={RouterLink} to="/loans/new" variant="contained">New Loan</Button>
      </Box>

      <Table>
        <TableHead>
          <TableRow>
            <TableCell>User</TableCell>
            <TableCell>Book</TableCell>
            <TableCell>Due</TableCell>
            <TableCell>Status</TableCell>
            <TableCell>Action</TableCell>
          </TableRow>
        </TableHead>
        <TableBody>
          {loans.map(l => (
            <TableRow key={l.id}>
              <TableCell>{l.user?.username}</TableCell>
              <TableCell>{l.book?.title}</TableCell>
              <TableCell>{l.dueDate}</TableCell>
              <TableCell>{l.status}</TableCell>
              <TableCell>
                {l.status === 'ACTIVE' && <Button variant="outlined" size="small" onClick={()=>onReturn(l.id)}>Return</Button>}
              </TableCell>
            </TableRow>
          ))}
        </TableBody>
      </Table>
    </Container>
  )
}
