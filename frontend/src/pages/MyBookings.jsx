
import { useEffect, useState } from 'react'
import { Link } from 'react-router-dom'
import api from '../services/api'

function MyBookings() {
  const [bookings, setBookings] = useState([])
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')
  const [cancellingId, setCancellingId] = useState(null)
  const [message, setMessage] = useState('')

  const fetchBookings = async () => {
    try {
      setError('')
      const response = await api.get('/bookings/me')
      setBookings(response.data)
    } catch (err) {
      setError(
        err.response?.data?.message || 'Unable to load your bookings.'
      )
    } finally {
      setLoading(false)
    }
  }

  useEffect(() => {
    fetchBookings()
  }, [])

  const handleCancel = async (bookingId) => {
    const confirmed = window.confirm(
      'Are you sure you want to cancel this booking?'
    )

    if (!confirmed) return

    setCancellingId(bookingId)
    setError('')
    setMessage('')

    try {
      await api.post(`/bookings/${bookingId}/cancel`)

      setMessage('Booking cancelled successfully.')

      await fetchBookings()
    } catch (err) {
      setError(
        err.response?.data?.message || 'Unable to cancel this booking.'
      )
    } finally {
      setCancellingId(null)
    }
  }

  const formatDate = (date) => {
    return new Date(date).toLocaleDateString('en-GB', {
      day: '2-digit',
      month: '2-digit',
      year: 'numeric',
    }).replaceAll('/', '-')
  }

  return (
    <div className="min-h-screen bg-slate-950 text-white">

      <nav className="border-b border-slate-800 px-6 py-5 flex justify-between items-center">
        <Link
          to="/events"
          className="text-2xl font-bold text-purple-400"
        >
          Eventify
        </Link>

        <Link
          to="/events"
          className="text-slate-300 hover:text-purple-400"
        >
          Explore Events
        </Link>
      </nav>

      <main className="max-w-6xl mx-auto px-6 py-12">

        <h1 className="text-3xl font-bold mb-2">
          My Bookings
        </h1>

        <p className="text-slate-400 mb-8">
          View and manage your event bookings.
        </p>

        {message && (
          <p className="text-green-400 mb-5">{message}</p>
        )}

        {error && (
          <p className="text-red-400 mb-5">{error}</p>
        )}

        {loading ? (
          <p className="text-slate-400">Loading bookings...</p>
        ) : bookings.length === 0 ? (
          <div className="bg-slate-900 border border-slate-800 rounded-2xl p-8 text-center">
            <h2 className="text-xl font-semibold mb-3">
              No bookings yet
            </h2>

            <p className="text-slate-400 mb-5">
              Explore upcoming events and book your tickets.
            </p>

            <Link
              to="/events"
              className="inline-block bg-purple-600 hover:bg-purple-700 px-6 py-3 rounded-xl"
            >
              Explore Events
            </Link>
          </div>
        ) : (
          <div className="grid gap-5">

            {[...bookings]
                .sort((a, b) => {
                    if (a.status === 'CONFIRMED' && b.status === 'CANCELLED') return -1
                    if (a.status === 'CANCELLED' && b.status === 'CONFIRMED') return 1
                    return 0
                })
                .map((booking) => (
              <div
                key={booking.id}
                className="bg-slate-900 border border-slate-800 rounded-2xl p-6"
              >
                <div className="flex flex-col md:flex-row md:justify-between gap-5">

                  <div>
                    <h2 className="text-xl font-bold mb-3">
                      {booking.eventName}
                    </h2>

                    <p className="text-slate-400 mb-2">
                      Booking ID: #{booking.id}
                    </p>

                    <p className="text-slate-400 mb-2">
                      Tickets: {booking.tickets}
                    </p>

                    <p className="text-slate-400 mb-2">
                      Booking Date: {formatDate(booking.bookedAt)}
                    </p>

                    <p className="text-white font-semibold">
                      Total: ₹{booking.totalPrice}
                    </p>
                  </div>

                  <div className="flex flex-col items-start md:items-end gap-4">

                    <span
                      className={`px-4 py-2 rounded-full text-sm font-medium ${
                        booking.status === 'CONFIRMED'
                          ? 'bg-green-500/10 text-green-400'
                          : 'bg-red-500/10 text-red-400'
                      }`}
                    >
                      {booking.status}
                    </span>

                    {booking.status === 'CONFIRMED' && (
                      <button
                        onClick={() => handleCancel(booking.id)}
                        disabled={cancellingId === booking.id}
                        className="bg-red-500/10 text-red-400 border border-red-500/30 px-5 py-2 rounded-lg hover:bg-red-500/20 disabled:opacity-50"
                      >
                        {cancellingId === booking.id
                          ? 'Cancelling...'
                          : 'Cancel Booking'}
                      </button>
                    )}

                  </div>
                </div>
              </div>
            ))}

          </div>
        )}

      </main>
    </div>
  )
}

export default MyBookings
