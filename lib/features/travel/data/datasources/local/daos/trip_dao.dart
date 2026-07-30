import 'package:drift/drift.dart';
import 'package:wanderlog/core/database/app_database.dart';
import 'package:wanderlog/core/database/tables.dart';

part 'trip_dao.g.dart';

@DriftAccessor(tables: [Trips])
class TripDao extends DatabaseAccessor<AppDatabase> with _$TripDaoMixin {
  TripDao(AppDatabase db) : super(db);

  /// Obtiene un Stream con todos los viajes ordenados por fecha de inicio (más recientes primero).
  Stream<List<TripDTO>> watchAllTrips() {
    return (select(trips)
          ..orderBy([
            (t) => OrderingTerm(expression: t.startDate, mode: OrderingMode.desc),
          ]))
        .watch();
  }

  /// Observa un viaje específico por su ID.
  Stream<TripDTO?> watchTripById(String id) {
    return (select(trips)..where((t) => t.id.equals(id))).watchSingleOrNull();
  }

  /// Lectura puntual de un viaje por su ID.
  Future<TripDTO?> getTripById(String id) {
    return (select(trips)..where((t) => t.id.equals(id))).getSingleOrNull();
  }

  /// Inserta un nuevo viaje.
  Future<int> insertTrip(TripsCompanion trip) {
    return into(trips).insert(trip);
  }

  /// Actualiza un viaje existente.
  Future<bool> updateTrip(TripsCompanion trip) {
    return update(trips).replace(trip);
  }

  /// Elimina un viaje por su ID (borrado en cascada en SQLite).
  Future<int> deleteTrip(String id) {
    return (delete(trips)..where((t) => t.id.equals(id))).go();
  }
}
