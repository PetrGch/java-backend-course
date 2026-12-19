In the 1.5 lab you treated bookings as plain data, a BookingRecord, and put the logic into functions that transform that data.

Today we push that idea further. We'll model the possible states of a payment, pending, authorized, captured, refunded or failed, as a closed set of records, and let the compiler check that every function handles every state. The Result type from 1.4, with exactly two cases, Ok and Err, is the textbook example of what we'll build.
