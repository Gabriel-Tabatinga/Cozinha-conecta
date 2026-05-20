import 'package:cozinhaconecta_mobile/screens/historico_pedidos_screen.dart';
import 'package:cozinhaconecta_mobile/screens/home_screen.dart';
import 'package:cozinhaconecta_mobile/screens/login_screen.dart';
import 'package:cozinhaconecta_mobile/screens/pedidos_por_mesa_screen.dart';
import 'package:cozinhaconecta_mobile/screens/settings_screen.dart';
import 'package:flutter/material.dart';
import 'package:go_router/go_router.dart';

final GoRouter appRouter = GoRouter(
  initialLocation: '/login',
  routes: <RouteBase>[
    GoRoute(
      path: '/login',
      name: 'login',
      builder: (BuildContext context, GoRouterState state) =>
          const LoginScreen(),
    ),
    GoRoute(
      path: '/home',
      name: 'home',
      builder: (BuildContext context, GoRouterState state) =>
          const HomeScreen(),
    ),
    GoRoute(
      path: '/settings',
      name: 'settings',
      builder: (BuildContext context, GoRouterState state) =>
          const SettingsScreen(),
    ),
    GoRoute(
      path: '/por-mesa',
      name: 'por_mesa',
      builder: (BuildContext context, GoRouterState state) =>
          const PedidosPorMesaScreen(),
    ),
    GoRoute(
      path: '/historico',
      name: 'historico',
      builder: (BuildContext context, GoRouterState state) =>
          const HistoricoPedidosScreen(),
    ),
  ],
);
