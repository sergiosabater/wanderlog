import 'package:drift/drift.dart';
import '../database.dart';
import '../tables.dart';

part 'trip_dao.g.dart';

@DriftAccessor(tables: [Trips])
class TripDao extends DatabaseAccessor<AppDatabase> with _$TripDaoMixin {
  TripDao(super.db);

  // Future
  Future<List<TripDTO>> getAllTripsSorted() {
    return (select(trips)
          ..orderBy([(t) => OrderingTerm.desc(t.startDate)]))
        .get();
  }

  Future<TripDTO?> getTripById(String id) {
    return (select(trips)..where((t) => t.id.equals(id))).getSingleOrNull();
  }

  // Streams (recomendado con Riverpod)
  Stream<List<TripDTO>> watchAllTripsSorted() {
    return (select(trips)
          ..orderBy([(t) => OrderingTerm.desc(t.startDate)]))
        .watch();
  }

  Stream<TripDTO?> watchTripById(String id) {
    return (select(trips)..where((t) => t.id.equals(id))).watchSingleOrNull();
  }

  // Insert / Update / Delete
  Future<int> insertTrip(TripsCompanion trip) => into(trips).insert(trip);

  Future<bool> updateTrip(TripsCompanion trip) => update(trips).replace(trip);

  Future<int> deleteTrip(String id) =>
      (delete(trips)..where((t) => t.id.equals(id))).go();
}