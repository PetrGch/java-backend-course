Collectors are where streams pay off for backend work, because reporting questions are mostly grouping questions.

Take “revenue per resource, sorted by name, excluding cancelled bookings”. Filter out the cancelled ones, then collect with groupingBy. groupingBy takes up to three arguments. The classifier gives each element's key, here the resource. The optional map factory picks the map type, here a TreeMap so the report is sorted. And the downstream collector decides what each group turns into. Without one, each group becomes a list. Here we use reducing, starting from BigDecimal dot ZERO, mapping each booking to its price and adding them up.

Downstream collectors are composable. Counting, summingInt, averagingInt, maxBy, toSet, and mapping, which transforms elements before collecting them, like “which customers used each resource”: group by resource, mapping each booking to its customer, into a set.

partitioningBy is a special case of grouping by a boolean predicate. It always produces exactly two keys, true and false, even when one side is empty, which makes it nicer than groupingBy for yes-or-no splits.

And remember: the default map is a HashMap, with no order. If the report is shown to people or compared in tests, pass TreeMap colon colon new.
