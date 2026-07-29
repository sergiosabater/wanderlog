// lib/features/travel/data/datasources/local/daos/trip_dao.dart
import 'package:drift/drift.dart';
import '../database.dart' as db;          // para AppDatabase
import '../tables.dart' as db_tables;      // para las tablas y columnas

part 'trip_dao.g.dart';

@DriftAccessor(tables: [db_tables.Trips])
class TripDao extends DatabaseAccessor<db.AppDatabase> with _$TripDaoMixin {
  TripDao(super.db);

  // Obtener todos los viajes ordenados por fecha de inicio descendente
  Future<List<db_tables.Trip>> getAllTripsSorted() {
    return (select(db_tables.trips)
          ..orderBy([(t) => OrderingTerm.desc(t.startDate)]))
        .get();
  }
}