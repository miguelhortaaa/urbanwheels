export function errorHandler(err, req, res, next) {
  const status = err.statusCode ?? err.status ?? 500;
  const message = err.message || 'Erro interno';
  res.status(status).json({
    message,
    status,
    timestamp: new Date().toISOString(),
  });
}
