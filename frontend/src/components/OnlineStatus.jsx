import React from 'react';

function OnlineStatus({ isOnline }) {
  return (
    <span className={`online-dot ${isOnline ? 'online' : 'offline'}`} />
  );
}

export default OnlineStatus;
