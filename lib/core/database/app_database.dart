import 'dart:io';

import 'package:drift/drift.dart';
import 'package:drift/native.dart';
import 'package:path/path.dart' as p;
import 'package:path_provider/path_provider.dart';

import 'package:wanderlog/core/database/tables.dart';
import 'package:wanderlog/features/travel/data/datasources/local/daos/trip_dao.dart';

part 'app_database.g.dart';

/// Base de datos principal de la aplicación Wanderlog basada en Drift.
///
/// Gestiona la persistencia local de los viajes y sus entidades asociadas.
@DriftDatabase(
  tables: [Trips, Countries, Cities, Places],
  daos: [TripDao],
)
class AppDatabase extends _$AppDatabase {
  /// Inicializa la base de datos recibiendo un [QueryExecutor].
  AppDatabase(super.e);

  @override
  int get schemaVersion => 1;
}

/// Abre y configura la conexión con la base de datos SQLite en almacenamiento local.
QueryExecutor openConnection() {
  return LazyDatabase(() async {
    final dbFolder = await getApplicationDocumentsDirectory();
    final file = File(p.join(dbFolder.path, 'wanderlog.sqlite'));
    return NativeDatabase.createInBackground(file);
  });
}
