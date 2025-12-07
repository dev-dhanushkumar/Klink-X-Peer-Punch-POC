import React from 'react';

/**
 * Landing page component
 */
const Landing = () => {
  return (
    <div className="min-h-screen">
      {/* Hero Section */}
      <section className="bg-gradient-to-br from-primary-600 to-secondary-600 text-white">
        <div className="container-custom py-20">
          <div className="text-center max-w-4xl mx-auto">
            <h1 className="text-5xl md:text-6xl font-bold mb-6">
              Track Your Coding Journey
            </h1>
            <p className="text-xl md:text-2xl mb-8 text-primary-100">
              DevMetrics helps developers visualize their productivity by
              analyzing GitHub activity and providing actionable insights.
            </p>
            <div className="flex gap-4 justify-center">
              <a href="/register" className="btn-primary text-lg px-8 py-3">
                Get Started
              </a>
              <a href="/login" className="btn-outline bg-white text-primary-600 border-white hover:bg-primary-50 text-lg px-8 py-3">
                Sign In
              </a>
            </div>
          </div>
        </div>
      </section>

      {/* Features Section */}
      <section className="py-20">
        <div className="container-custom">
          <h2 className="text-center mb-12">Features</h2>
          <div className="grid md:grid-cols-3 gap-8">
            <div className="card-hover text-center">
              <div className="text-4xl mb-4">📊</div>
              <h3 className="mb-2">Analytics Dashboard</h3>
              <p className="text-gray-600">
                Comprehensive analytics with contribution heatmaps, language
                statistics, and commit trends.
              </p>
            </div>
            <div className="card-hover text-center">
              <div className="text-4xl mb-4">🔗</div>
              <h3 className="mb-2">GitHub Integration</h3>
              <p className="text-gray-600">
                Seamlessly connect your GitHub account and sync your
                repositories automatically.
              </p>
            </div>
            <div className="card-hover text-center">
              <div className="text-4xl mb-4">📈</div>
              <h3 className="mb-2">Goal Tracking</h3>
              <p className="text-gray-600">
                Set coding goals, track your progress, and maintain your
                commit streak.
              </p>
            </div>
          </div>
        </div>
      </section>

      {/* Footer */}
      <footer className="bg-gray-900 text-white py-8">
        <div className="container-custom text-center">
          <p>&copy; 2025 DevMetrics. Built with ❤️ by developers, for developers.</p>
        </div>
      </footer>
    </div>
  );
};

export default Landing;
