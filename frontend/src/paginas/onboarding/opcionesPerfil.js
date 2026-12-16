/** Opciones del perfil financiero (RF-05, sección 6.1) con su texto para la interfaz. */
export const ESTADOS_LABORALES = {
  EMPLEADO: 'Empleado',
  INDEPENDIENTE: 'Independiente',
  DESEMPLEADO: 'Desempleado',
}

export const TIPOS_INGRESO = {
  FIJO: 'Fijo',
  VARIABLE: 'Variable',
  MIXTO: 'Mixto',
}

export const FRECUENCIAS = {
  DIARIA: 'Diaria',
  SEMANAL: 'Semanal',
  QUINCENAL: 'Quincenal',
  MENSUAL: 'Mensual',
}

/** Texto de la etiqueta del monto base según la frecuencia. */
export const MONTO_POR_FRECUENCIA = {
  DIARIA: '¿Cuánto recibes al día?',
  SEMANAL: '¿Cuánto recibes cada semana?',
  QUINCENAL: '¿Cuánto recibes cada quincena?',
  MENSUAL: '¿Cuánto recibes al mes?',
}

/**
 * Preguntas de opción única de la encuesta de /onboarding, en orden. Cada opción explica qué
 * significa, para que el usuario no tenga que adivinar entre "fijo", "variable" y "mixto".
 */
export const PREGUNTAS_OPCION = {
  estadoLaboral: {
    titulo: '¿Cuál es tu situación laboral?',
    ayuda: 'Define qué parte de tu ingreso te sugerimos gastar.',
    opciones: {
      EMPLEADO: { texto: ESTADOS_LABORALES.EMPLEADO, icono: 'briefcase', detalle: 'Trabajas para una empresa o persona' },
      INDEPENDIENTE: { texto: ESTADOS_LABORALES.INDEPENDIENTE, icono: 'person-workspace', detalle: 'Trabajas por tu cuenta o por proyectos' },
      DESEMPLEADO: { texto: ESTADOS_LABORALES.DESEMPLEADO, icono: 'search', detalle: 'Hoy no tienes trabajo, pero recibes algún dinero' },
    },
  },
  tipoIngreso: {
    titulo: '¿Cómo es el dinero que recibes?',
    ayuda: 'Piensa en los últimos meses.',
    opciones: {
      FIJO: { texto: TIPOS_INGRESO.FIJO, icono: 'pause-circle', detalle: 'Siempre recibes lo mismo' },
      VARIABLE: { texto: TIPOS_INGRESO.VARIABLE, icono: 'activity', detalle: 'Cambia de un pago a otro' },
      MIXTO: { texto: TIPOS_INGRESO.MIXTO, icono: 'layers', detalle: 'Una parte fija y otra que cambia' },
    },
  },
  frecuenciaIngreso: {
    titulo: '¿Cada cuánto lo recibes?',
    ayuda: 'Con esto calculamos tu ingreso del mes.',
    opciones: {
      DIARIA: { texto: FRECUENCIAS.DIARIA, icono: 'calendar-day', detalle: 'Todos los días' },
      SEMANAL: { texto: FRECUENCIAS.SEMANAL, icono: 'calendar-week', detalle: 'Una vez por semana' },
      QUINCENAL: { texto: FRECUENCIAS.QUINCENAL, icono: 'calendar-range', detalle: 'Cada 15 días' },
      MENSUAL: { texto: FRECUENCIAS.MENSUAL, icono: 'calendar-month', detalle: 'Una vez al mes' },
    },
  },
}

/** Pregunta del saldo inicial de cada método de pago marcado. */
export const PREGUNTA_SALDO = {
  EFECTIVO: '¿Cuánto tienes hoy en efectivo?',
  DEBITO: '¿Cuánto tienes hoy en tu cuenta débito?',
  CREDITO: '¿Cuánto tienes disponible en crédito?',
}
