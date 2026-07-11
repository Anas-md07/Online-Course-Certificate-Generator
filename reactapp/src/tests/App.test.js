import React from 'react';
import { render, screen, fireEvent, waitFor } from '@testing-library/react';
import App from '../App';
import "@testing-library/jest-dom"

// Global mock
beforeEach(() => {
  global.fetch = jest.fn(() =>
    Promise.resolve({
      ok: true,
      json: () => Promise.resolve([]),
    })
  );
  window.alert = jest.fn();
});

test('React_BuildUIComponents_rendersNavbarLinksCorrectly', () => {
  render(<App />);
  expect(screen.getByText('Home')).toBeInTheDocument();
  expect(screen.getByText('Courses')).toBeInTheDocument();
  expect(screen.getByText('Add Course')).toBeInTheDocument();
});

test('React_BuildUIComponents_navigatesToHomePage', () => {
  render(<App />);
  expect(screen.getByText('Welcome to LMS Lite')).toBeInTheDocument();
});

test('React_BuildUIComponents_navigatesToCoursesPage', async () => {
  window.history.pushState({}, 'Courses Page', '/courses');
  render(<App />);
  expect(await screen.findByText('All Courses')).toBeInTheDocument();
});

test('React_UITestingAndResponsivenessFixes_showsNoCoursesMessage', async () => {
  window.history.pushState({}, 'Courses Page', '/courses');
  render(<App />);
  expect(await screen.findByText('No courses found.')).toBeInTheDocument();
});

test('React_BuildUIComponents_navigatesToAddCoursePage', () => {
  window.history.pushState({}, 'Add Course', '/add-course');
  render(<App />);
  expect(screen.getByText('Add New Course')).toBeInTheDocument();
});

test('React_APIIntegration_TestingAndAPIDocumentation_submitsCourseFormSuccessfully', async () => {
  fetch.mockImplementationOnce(() =>
    Promise.resolve({ ok: true, json: () => Promise.resolve({}) })
  );

  window.history.pushState({}, 'Add Course', '/add-course');
  render(<App />);

  fireEvent.change(screen.getByPlaceholderText('Course Title'), {
    target: { value: 'Test Course' },
  });
  fireEvent.change(screen.getByPlaceholderText('Instructor Name'), {
    target: { value: 'Instructor X' },
  });
  fireEvent.change(screen.getByPlaceholderText('Module 1'), {
    target: { value: 'Module A' },
  });
  fireEvent.change(screen.getByPlaceholderText('Question 1'), {
    target: { value: 'What is 2+2*4' },
  });

  fireEvent.click(screen.getByText('Create Course'));

  await waitFor(() => {
    expect(window.alert).toHaveBeenCalledWith('Course created successfully');
  });
});

test('React_BuildUIComponents_addsMultipleModulesFields', () => {
  window.history.pushState({}, 'Add Course', '/add-course');
  render(<App />);

  fireEvent.click(screen.getByText('Add Module'));
  expect(screen.getAllByPlaceholderText(/Module/)).toHaveLength(2);
});

test('React_BuildUIComponents_addsMultipleQuizQuestions', () => {
  window.history.pushState({}, 'Add Course', '/add-course');
  render(<App />);

  fireEvent.click(screen.getByText('Add Question'));
  expect(screen.getAllByPlaceholderText(/Question/)).toHaveLength(2);
});

test('React_APIIntegration_TestingAndAPIDocumentation_courseListRendersCoursesFromApi', async () => {
  fetch.mockImplementationOnce(() =>
    Promise.resolve({
      ok: true,
      json: () =>
        Promise.resolve([
          {
            id: 1,
            courseTitle: 'Physics',
            instructorName: 'Dr. Smith',
          },
        ]),
    })
  );

  window.history.pushState({}, 'Courses Page', '/courses');
  render(<App />);

  expect(await screen.findByText('Physics')).toBeInTheDocument();
  expect(screen.getByText('by Dr. Smith')).toBeInTheDocument();
});

test('React_APIIntegration_TestingAndAPIDocumentation_invalidApiCallShowsAlert', async () => {
  fetch.mockImplementationOnce(() => Promise.reject('API error'));
  window.history.pushState({}, 'Courses Page', '/courses');
  render(<App />);

  await waitFor(() =>
    expect(window.alert).toHaveBeenCalledWith('Failed to load courses')
  );
});
