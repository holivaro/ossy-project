import React from 'react';

function Dashboard() {
  return (
    <div>
      <h1 className="text-3xl font-bold text-gray-900 mb-6">Dashboard</h1>
      
      <div className="grid grid-cols-1 md:grid-cols-3 gap-6 mb-8">
        <div className="bg-white rounded-lg shadow p-6">
          <h3 className="text-lg font-semibold text-gray-700 mb-2">Total Repositories</h3>
          <p className="text-3xl font-bold text-blue-600">4</p>
        </div>
        
        <div className="bg-white rounded-lg shadow p-6">
          <h3 className="text-lg font-semibold text-gray-700 mb-2">Total Artifacts</h3>
          <p className="text-3xl font-bold text-green-600">0</p>
        </div>
        
        <div className="bg-white rounded-lg shadow p-6">
          <h3 className="text-lg font-semibold text-gray-700 mb-2">Storage Used</h3>
          <p className="text-3xl font-bold text-purple-600">0 MB</p>
        </div>
      </div>
      
      <div className="bg-white rounded-lg shadow p-6">
        <h2 className="text-xl font-bold text-gray-900 mb-4">Quick Start</h2>
        
        <div className="space-y-4">
          <div>
            <h3 className="font-semibold text-gray-800 mb-2">Maven Configuration</h3>
            <pre className="bg-gray-100 p-4 rounded text-sm overflow-x-auto">
{`<mirror>
  <id>ossy</id>
  <mirrorOf>central</mirrorOf>
  <url>http://localhost:8080/repository/maven-central-proxy</url>
</mirror>`}
            </pre>
          </div>
          
          <div>
            <h3 className="font-semibold text-gray-800 mb-2">NPM Configuration</h3>
            <pre className="bg-gray-100 p-4 rounded text-sm overflow-x-auto">
{`npm config set registry http://localhost:8080/npm/npmjs-proxy/`}
            </pre>
          </div>
        </div>
      </div>
    </div>
  );
}

export default Dashboard;
