import { useEffect, useState } from 'react';
import Header from '../components/Header';
import Notice from '../components/Notice';
import AllocationTable from '../components/AllocationTable';
import { fetchAllAllocations } from '../api/adminApi';
import { getErrorMessage } from '../api/errors';

// Admin home page: read-only overview of every TA allocation.
export default function AdminDashboard() {
  const [allocations, setAllocations] = useState([]);
  const [loading, setLoading] = useState(true);
  const [notice, setNotice] = useState(null);

  useEffect(() => {
    fetchAllAllocations()
      .then(setAllocations)
      .catch((error) => setNotice({ type: 'error', text: getErrorMessage(error) }))
      .finally(() => setLoading(false));
  }, []);

  return (
    <>
      <Header />
      <main className="page">
        <div className="page-title">
          <h1>Administrator dashboard</h1>
          <p>Overview of all TA allocations across courses. Faculty members register the TAs.</p>
        </div>

        <Notice notice={notice} onClose={() => setNotice(null)} />

        <section className="card">
          <h2>All TA allocations {!loading && <span className="badge">{allocations.length}</span>}</h2>
          <AllocationTable
            allocations={allocations}
            loading={loading}
            emptyTitle="No TA allocations yet"
            emptyText="Once faculty register TAs, they will be listed here."
          />
        </section>
      </main>
    </>
  );
}
